package org.example.dao;

import org.example.entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserDaoIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private UserDao userDao;

    @BeforeAll
    void setupAll() {

        System.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());
        System.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        System.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        System.setProperty("hibernate.show_sql", "false");
        System.setProperty("hibernate.format_sql", "false");
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();


        try (Session session = org.example.hibernate.HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.createQuery("DELETE FROM User").executeUpdate();
            tx.commit();
        }
    }

    @AfterAll
    void tearDownAll() {
        org.example.hibernate.HibernateUtil.shutdown();
    }

    @Test
    void save_ShouldPersistUser_WhenValidUserProvided() {
        
        User user = new User("Test User", "test@example.com", 25);

        
        User savedUser = userDao.save(user);

        
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals("Test User", savedUser.getName());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals(25, savedUser.getAge());
        assertNotNull(savedUser.getCreatedAt());
    }

    @Test
    void findById_ShouldReturnUser_WhenUserExists() {
        
        User user = new User("Test User", "test@example.com", 25);
        User savedUser = userDao.save(user);
        Long userId = savedUser.getId();

        
        Optional<User> foundUser = userDao.findById(userId);

        
        assertTrue(foundUser.isPresent());
        assertEquals(userId, foundUser.get().getId());
        assertEquals("test@example.com", foundUser.get().getEmail());
    }

    @Test
    void findById_ShouldReturnEmptyOptional_WhenUserDoesNotExist() {
        
        Optional<User> foundUser = userDao.findById(999L);

        
        assertFalse(foundUser.isPresent());
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenUserExists() {
        
        User user = new User("Test User", "test@example.com", 25);
        userDao.save(user);

        
        Optional<User> foundUser = userDao.findByEmail("test@example.com");

        
        assertTrue(foundUser.isPresent());
        assertEquals("test@example.com", foundUser.get().getEmail());
    }

    @Test
    void findByEmail_ShouldReturnEmptyOptional_WhenUserDoesNotExist() {
        
        Optional<User> foundUser = userDao.findByEmail("nonexistent@example.com");

        
        assertFalse(foundUser.isPresent());
    }

    @Test
    void findAll_ShouldReturnAllUsers() {
        
        userDao.save(new User("User 1", "user1@example.com", 25));
        userDao.save(new User("User 2", "user2@example.com", 30));
        userDao.save(new User("User 3", "user3@example.com", 35));

        
        List<User> users = userDao.findAll();

        
        assertEquals(3, users.size());
    }

    @Test
    void findAll_ShouldReturnEmptyList_WhenNoUsersExist() {
        
        List<User> users = userDao.findAll();

        
        assertTrue(users.isEmpty());
    }

    @Test
    void update_ShouldUpdateUser_WhenValidChangesProvided() {
        
        User user = new User("Original Name", "original@example.com", 25);
        User savedUser = userDao.save(user);

        savedUser.setName("Updated Name");
        savedUser.setEmail("updated@example.com");
        savedUser.setAge(30);

        
        User updatedUser = userDao.update(savedUser);

        
        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("updated@example.com", updatedUser.getEmail());
        assertEquals(30, updatedUser.getAge());


        Optional<User> foundUser = userDao.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals("Updated Name", foundUser.get().getName());
    }

    @Test
    void delete_ShouldRemoveUser_WhenUserExists() {
        
        User user = new User("Test User", "test@example.com", 25);
        User savedUser = userDao.save(user);
        Long userId = savedUser.getId();


        assertTrue(userDao.findById(userId).isPresent());

        
        userDao.delete(userId);

        
        Optional<User> foundUser = userDao.findById(userId);
        assertFalse(foundUser.isPresent());
    }

    @Test
    void delete_ShouldNotThrowException_WhenUserDoesNotExist() {
        assertDoesNotThrow(() -> userDao.delete(999L));
    }

    @Test
    void existsById_ShouldReturnTrue_WhenUserExists() {
        
        User user = new User("Test User", "test@example.com", 25);
        User savedUser = userDao.save(user);

        
        boolean exists = userDao.existsById(savedUser.getId());

        
        assertTrue(exists);
    }

    @Test
    void existsById_ShouldReturnFalse_WhenUserDoesNotExist() {
        
        boolean exists = userDao.existsById(999L);

        
        assertFalse(exists);
    }

    @Test
    void existsByEmail_ShouldReturnTrue_WhenEmailExists() {
        
        User user = new User("Test User", "test@example.com", 25);
        userDao.save(user);

        
        boolean exists = userDao.existsByEmail("test@example.com");

        
        assertTrue(exists);
    }

    @Test
    void existsByEmail_ShouldReturnFalse_WhenEmailDoesNotExist() {
        
        boolean exists = userDao.existsByEmail("nonexistent@example.com");

      
        assertFalse(exists);
    }

    @Test
    void save_ShouldThrowException_WhenDuplicateEmail() {
        
        User user1 = new User("User 1", "duplicate@example.com", 25);
        userDao.save(user1);

        User user2 = new User("User 2", "duplicate@example.com", 30);

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userDao.save(user2));

        assertTrue(exception.getMessage().contains("Failed to save user"));
    }

    @Test
    void save_ShouldGenerateUniqueIds_ForMultipleUsers() {
        
        User user1 = new User("User 1", "user1@example.com", 25);
        User user2 = new User("User 2", "user2@example.com", 30);
        User user3 = new User("User 3", "user3@example.com", 35);

        
        User savedUser1 = userDao.save(user1);
        User savedUser2 = userDao.save(user2);
        User savedUser3 = userDao.save(user3);

        
        assertNotNull(savedUser1.getId());
        assertNotNull(savedUser2.getId());
        assertNotNull(savedUser3.getId());

        assertNotEquals(savedUser1.getId(), savedUser2.getId());
        assertNotEquals(savedUser1.getId(), savedUser3.getId());
        assertNotEquals(savedUser2.getId(), savedUser3.getId());
    }
}
package org.example.integration;

import org.example.dao.UserDao;
import org.example.dao.UserDaoImpl;
import org.example.entity.User;
import org.example.service.UserService;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserServiceIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private UserService userService;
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
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();
        userService = new UserService(userDao);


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
    void createUser_ShouldPersistUser_ThroughServiceLayer() {
        
        User createdUser = userService.createUser("Integration Test", "integration@test.com", 28);

        
        assertNotNull(createdUser);
        assertNotNull(createdUser.getId());
        assertEquals("Integration Test", createdUser.getName());
        assertEquals("integration@test.com", createdUser.getEmail());
        assertEquals(28, createdUser.getAge());


        var foundUser = userDao.findById(createdUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals("integration@test.com", foundUser.get().getEmail());
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailAlreadyExists() {
        
        userService.createUser("First User", "duplicate@test.com", 25);


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("Second User", "duplicate@test.com", 30)
        );

        assertEquals("User with email duplicate@test.com already exists", exception.getMessage());
    }

    @Test
    void getUserById_ShouldReturnUser_ThroughServiceLayer() {
        
        User createdUser = userService.createUser("Test User", "test@service.com", 30);

        
        var foundUser = userService.getUserById(createdUser.getId());

        
        assertTrue(foundUser.isPresent());
        assertEquals(createdUser.getId(), foundUser.get().getId());
        assertEquals("test@service.com", foundUser.get().getEmail());
    }

    @Test
    void updateUser_ShouldUpdateUser_ThroughServiceLayer() {
        
        User createdUser = userService.createUser("Original Name", "original@test.com", 25);

        
        User updatedUser = userService.updateUser(
                createdUser.getId(),
                "Updated Name",
                "updated@test.com",
                30
        );

        
        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("updated@test.com", updatedUser.getEmail());
        assertEquals(30, updatedUser.getAge());


        var foundUser = userService.getUserById(createdUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals("Updated Name", foundUser.get().getName());
    }

    @Test
    void deleteUser_ShouldRemoveUser_ThroughServiceLayer() {
        
        User createdUser = userService.createUser("To Delete", "delete@test.com", 40);
        Long userId = createdUser.getId();


        assertTrue(userService.userExists(userId));

        
        userService.deleteUser(userId);

        
        assertFalse(userService.userExists(userId));
        assertFalse(userService.getUserById(userId).isPresent());
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers_ThroughServiceLayer() {
        
        userService.createUser("User 1", "user1@test.com", 20);
        userService.createUser("User 2", "user2@test.com", 25);
        userService.createUser("User 3", "user3@test.com", 30);

        
        List<User> users = userService.getAllUsers();

        
        assertEquals(3, users.size());


        List<String> emails = users.stream().map(User::getEmail).toList();
        assertTrue(emails.contains("user1@test.com"));
        assertTrue(emails.contains("user2@test.com"));
        assertTrue(emails.contains("user3@test.com"));
    }

    @Test
    void getUserByEmail_ShouldReturnUser_ThroughServiceLayer() {
        
        userService.createUser("Email Test", "email@test.com", 35);

        
        var foundUser = userService.getUserByEmail("email@test.com");

        
        assertTrue(foundUser.isPresent());
        assertEquals("email@test.com", foundUser.get().getEmail());
        assertEquals(35, foundUser.get().getAge());
    }

    @Test
    void updateUser_ShouldThrowException_WhenNewEmailAlreadyExists() {
        
        userService.createUser("First User", "first@test.com", 25);
        User secondUser = userService.createUser("Second User", "second@test.com", 30);


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(secondUser.getId(), "Second User", "first@test.com", 30)
        );

        assertEquals("Email first@test.com is already taken", exception.getMessage());
    }

    @Test
    void updateUser_ShouldAllowSameEmail_WhenNotChanging() {
        
        User user = userService.createUser("Test User", "same@test.com", 25);

        
        User updatedUser = userService.updateUser(user.getId(), "Updated Name", "same@test.com", 30);

        
        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("same@test.com", updatedUser.getEmail());
        assertEquals(30, updatedUser.getAge());
    }

    @Test
    void createUser_ShouldHandleNullAge() {
        
        User user = userService.createUser("No Age", "noage@test.com", null);

        
        assertNotNull(user);
        assertNull(user.getAge());
        assertEquals("noage@test.com", user.getEmail());
    }

    @Test
    void updateUser_ShouldHandleNullValues_ForOptionalFields() {
        
        User user = userService.createUser("Full User", "full@test.com", 40);


        User updatedUser = userService.updateUser(user.getId(), null, "updated@test.com", null);

        
        assertEquals("Full User", updatedUser.getName());
        assertEquals("updated@test.com", updatedUser.getEmail());
        assertEquals(40, updatedUser.getAge());
    }
}
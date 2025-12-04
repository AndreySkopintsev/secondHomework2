package org.example.service;

import org.example.dao.UserDao;
import org.example.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("John Doe", "john@example.com", 30);
        testUser.setId(1L);
        testUser.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createUser_ShouldReturnUser_WhenValidDataProvided() {
        
        when(userDao.existsByEmail("john@example.com")).thenReturn(false);
        when(userDao.save(any(User.class))).thenReturn(testUser);

        
        User result = userService.createUser("John Doe", "john@example.com", 30);

        
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userDao).existsByEmail("john@example.com");
        verify(userDao).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailIsNull() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John Doe", null, 30)
        );

        assertEquals("Email cannot be null or empty", exception.getMessage());
        verify(userDao, never()).existsByEmail(anyString());
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailIsEmpty() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John Doe", "", 30)
        );

        assertEquals("Email cannot be null or empty", exception.getMessage());
        verify(userDao, never()).existsByEmail(anyString());
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailAlreadyExists() {
        
        when(userDao.existsByEmail("existing@example.com")).thenReturn(true);


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John Doe", "existing@example.com", 30)
        );

        assertEquals("User with email existing@example.com already exists",
                exception.getMessage());
        verify(userDao).existsByEmail("existing@example.com");
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void getUserById_ShouldReturnUser_WhenUserExists() {
        
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));

        
        Optional<User> result = userService.getUserById(1L);

        
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
        verify(userDao).findById(1L);
    }

    @Test
    void getUserById_ShouldReturnEmpty_WhenUserDoesNotExist() {
        
        when(userDao.findById(999L)).thenReturn(Optional.empty());

        
        Optional<User> result = userService.getUserById(999L);

        
        assertFalse(result.isPresent());
        verify(userDao).findById(999L);
    }

    @Test
    void getUserByEmail_ShouldReturnUser_WhenUserExists() {
        
        when(userDao.findByEmail("john@example.com")).thenReturn(Optional.of(testUser));

        
        Optional<User> result = userService.getUserByEmail("john@example.com");

        
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
        verify(userDao).findByEmail("john@example.com");
    }

    @Test
    void updateUser_ShouldUpdateUser_WhenValidDataProvided() {
        
        User updatedUser = new User("John Updated", "john.updated@example.com", 35);
        updatedUser.setId(1L);

        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        when(userDao.existsByEmail("john.updated@example.com")).thenReturn(false);
        when(userDao.update(any(User.class))).thenReturn(updatedUser);

        
        User result = userService.updateUser(1L, "John Updated", "john.updated@example.com", 35);

        
        assertEquals("John Updated", result.getName());
        assertEquals("john.updated@example.com", result.getEmail());
        assertEquals(35, result.getAge());

        verify(userDao).findById(1L);
        verify(userDao).existsByEmail("john.updated@example.com");
        verify(userDao).update(any(User.class));
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotFound() {
        
        when(userDao.findById(999L)).thenReturn(Optional.empty());


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(999L, "New Name", "new@email.com", 40)
        );

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userDao).findById(999L);
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void updateUser_ShouldNotCheckEmail_WhenEmailNotChanged() {
        
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        when(userDao.update(any(User.class))).thenReturn(testUser);

        
        userService.updateUser(1L, "John Updated", "john@example.com", 35);

        
        verify(userDao, never()).existsByEmail(anyString());
        verify(userDao).update(any(User.class));
    }

    @Test
    void updateUser_ShouldThrowException_WhenNewEmailAlreadyTaken() {
        
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        when(userDao.existsByEmail("taken@example.com")).thenReturn(true);


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(1L, "John", "taken@example.com", 30)
        );

        assertEquals("Email taken@example.com is already taken", exception.getMessage());
        verify(userDao).findById(1L);
        verify(userDao).existsByEmail("taken@example.com");
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void deleteUser_ShouldDeleteUser_WhenUserExists() {
        
        when(userDao.existsById(1L)).thenReturn(true);
        doNothing().when(userDao).delete(1L);

        
        userService.deleteUser(1L);

        
        verify(userDao).existsById(1L);
        verify(userDao).delete(1L);
    }

    @Test
    void deleteUser_ShouldThrowException_WhenUserNotFound() {
        
        when(userDao.existsById(999L)).thenReturn(false);


        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.deleteUser(999L)
        );

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userDao).existsById(999L);
        verify(userDao, never()).delete(anyLong());
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        
        List<User> users = List.of(testUser);
        when(userDao.findAll()).thenReturn(users);

        
        List<User> result = userService.getAllUsers();

        
        assertEquals(1, result.size());
        assertEquals(testUser, result.get(0));
        verify(userDao).findAll();
    }

    @Test
    void userExists_ShouldReturnTrue_WhenUserExists() {
        
        when(userDao.existsById(1L)).thenReturn(true);

        
        boolean result = userService.userExists(1L);

        
        assertTrue(result);
        verify(userDao).existsById(1L);
    }

    @Test
    void userExistsByEmail_ShouldReturnTrue_WhenEmailExists() {
        
        when(userDao.existsByEmail("john@example.com")).thenReturn(true);

        
        boolean result = userService.userExistsByEmail("john@example.com");

        
        assertTrue(result);
        verify(userDao).existsByEmail("john@example.com");
    }

    @Test
    void updateUser_ShouldAllowPartialUpdates() {
        
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        when(userDao.update(any(User.class))).thenReturn(testUser);


        userService.updateUser(1L, "New Name", null, null);

        
        verify(userDao).findById(1L);
        verify(userDao, never()).existsByEmail(anyString());
        verify(userDao).update(any(User.class));
    }
}
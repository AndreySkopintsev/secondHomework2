package org.example.service;

import org.example.dao.UserDao;
import org.example.dao.UserDaoImpl;
import org.example.entity.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);
    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDaoImpl();
    }

    // Constructor for testing (dependency injection)
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(String name, String email, Integer age) {
        logger.info("Creating new user: {}", email);

        // Validate input
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        if (userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }

        User user = new User(name, email, age);
        return userDao.save(user);
    }

    public Optional<User> getUserById(Long id) {
        logger.debug("Getting user by id: {}", id);
        return userDao.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        logger.debug("Getting user by email: {}", email);
        return userDao.findByEmail(email);
    }

    public List<User> getAllUsers() {
        logger.debug("Getting all users");
        return userDao.findAll();
    }

    public User updateUser(Long id, String name, String email, Integer age) {
        logger.info("Updating user: {}", id);

        User existingUser = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Check if email is being changed and if it's already taken
        if (email != null && !email.equals(existingUser.getEmail())) {
            if (userDao.existsByEmail(email)) {
                throw new IllegalArgumentException("Email " + email + " is already taken");
            }
            existingUser.setEmail(email);
        }

        if (name != null) {
            existingUser.setName(name);
        }

        if (age != null) {
            existingUser.setAge(age);
        }

        return userDao.update(existingUser);
    }

    public void deleteUser(Long id) {
        logger.info("Deleting user: {}", id);

        if (!userDao.existsById(id)) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }

        userDao.delete(id);
    }

    public boolean userExists(Long id) {
        return userDao.existsById(id);
    }

    public boolean userExistsByEmail(String email) {
        return userDao.existsByEmail(email);
    }
}
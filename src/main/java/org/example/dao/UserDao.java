package org.example.dao;

import org.example.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserDao {
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    User update(User user);
    void delete(Long id);
    boolean existsById(Long id);
    boolean existsByEmail(String email);
}
package com.example.tasktrackerapi.service;

import com.example.tasktrackerapi.annotation.Monitored;
import com.example.tasktrackerapi.entity.User;
import com.example.tasktrackerapi.enums.UserRole;
import com.example.tasktrackerapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    /**
     * Найти всех пользователей
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Найти пользователя по ID
     *
     * @Monitored - замер по производительности
     */
    @Monitored(value = "Find user by ID", threshold = 500)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    /**
     * Найти пользователя по имени пользователя
     */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    /**
     * Найти пользователя по email
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    /**
     * Создать пользователя
     *
     * @Secured     - проверка прав
     * @Monitored   - замер времени
     */
    @Transactional
//    @Secured(role = "ADMIN")
    @Monitored(value = "Create user", threshold = 1000)
    public User create(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty())
            throw new IllegalArgumentException("Username is required");

        if (user.getEmail() == null || user.getEmail().isEmpty())
            throw new IllegalArgumentException("Email is required");

        if (user.getPassword() == null || user.getPassword().isEmpty())
            throw new IllegalArgumentException("Password is required");

        if (userRepository.existsByUsername(user.getUsername()))
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());

        if (userRepository.existsByEmail(user.getEmail()))
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());

        return userRepository.save(user);
    }

    /**
     * Обновить пользователя
     */
    @Transactional
//    @Secured(role = "ADMIN")
    @Monitored(value = "Update user", threshold = 1000)
    public User update(Long id, User updatedUser) {
        User user = findById(id);

        if (updatedUser.getUsername() != null && !updatedUser.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(updatedUser.getUsername()))
                throw new IllegalArgumentException("Username already exists: " + updatedUser.getUsername());
            user.setUsername(updatedUser.getUsername());
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail()))
                throw new IllegalArgumentException("Email already exists: " + updatedUser.getEmail());
            user.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getFirstName() != null)
            user.setFirstName(updatedUser.getFirstName());

        if (updatedUser.getLastName() != null)
            user.setLastName(updatedUser.getLastName());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty())
            user.setPassword(updatedUser.getPassword());

        if (updatedUser.getRole() != null)
            user.setRole(updatedUser.getRole());

        if (updatedUser.getActive() != null)
            user.setActive(updatedUser.getActive());

        return userRepository.save(user);
    }

    /**
     * Удалить пользователя
     *
     * Только ADMIN может удалять
     */
    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    /**
     * Найти пользователей по роли
     */
    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    /**
     * Найти активных пользователей
     */
    public List<User> findActiveUsers() {
        return userRepository.findByActive(true);
    }

    /**
     * Деактивировать пользователя
     */
    @Transactional
    public void deactivateUser(Long id) {
        User user = findById(id);
        user.setActive(false);
        userRepository.save(user);
    }

    /**
     * Активировать пользователя
     */
    @Transactional
    public void activateUser(Long id) {
        User user = findById(id);
        user.setActive(true);
        userRepository.save(user);
    }
}

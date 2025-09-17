package com.tarantula.service;

import com.tarantula.model.User;
import com.tarantula.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for User management and authentication
 * Java 11 Compatible Version
 */
@Service
@Transactional
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByLogin(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public List<User> findAllActiveUsers() {
        return userRepository.findByDeletedFalse();
    }

    public List<User> findAdminUsers() {
        return userRepository.findByAdminTrue();
    }

    public List<User> findUsersByProject(Long projectId) {
        return userRepository.findByProjectId(projectId);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User createUser(String login, String email, String password, String realname, boolean admin) {
        if (userRepository.existsByLogin(login)) {
            throw new IllegalArgumentException("User with login '" + login + "' already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email '" + email + "' already exists");
        }

        User user = new User(login, email, passwordEncoder.encode(password), realname);
        user.setAdmin(admin);

        return userRepository.save(user);
    }

    public User updateUser(Long userId, String email, String realname, Boolean admin, User updater) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!updater.isAdmin() && !updater.getId().equals(userId)) {
            throw new SecurityException("Insufficient permissions to update user");
        }

        user.setEmail(email);
        user.setRealname(realname);

        if (admin != null && updater.isAdmin()) {
            user.setAdmin(admin);
        }

        return userRepository.save(user);
    }

    public void changePassword(Long userId, String currentPassword, String newPassword, User requester) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!requester.isAdmin() && !requester.getId().equals(userId)) {
            throw new SecurityException("Insufficient permissions to change password");
        }

        if (!requester.isAdmin() || requester.getId().equals(userId)) {
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void deleteUser(Long userId, User admin) {
        if (!admin.isAdmin()) {
            throw new SecurityException("Only admins can delete users");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setDeleted(true);
        userRepository.save(user);
    }

    public boolean validateLogin(String login, String password) {
        Optional<User> userOpt = userRepository.findByLogin(login);
        if (!userOpt.isPresent()) {
            return false;
        }

        User user = userOpt.get();
        return !user.isDeleted() && passwordEncoder.matches(password, user.getPassword());
    }
}
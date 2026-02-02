package com.rental.vehicle.service.impl;

import com.rental.vehicle.model.User;
import com.rental.vehicle.repository.UserRepository;
import com.rental.vehicle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public int registerUser(User user) {
        // Encode password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public boolean updateUser(User user) {
        // Get existing user to preserve password
        Optional<User> existingUser = userRepository.findById(user.getUserId());
        if (existingUser.isPresent()) {
            // Keep the existing password
            user.setPassword(existingUser.get().getPassword());
            return userRepository.update(user);
        }
        return false;
    }

    @Override
    public Optional<User> getUserById(int userId) {
        return userRepository.findById(userId);
    }

    @Override
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    @Override
    public boolean deleteUser(int userId) {
        return userRepository.delete(userId);
    }

    @Override
    public boolean updateUserStatus(int userId, boolean active) {
        return userRepository.updateStatus(userId, active);
    }

    @Override
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify current password
            if (passwordEncoder.matches(currentPassword, user.getPassword())) {
                // Encode and update new password
                String encodedPassword = passwordEncoder.encode(newPassword);
                return userRepository.updatePassword(userId, encodedPassword);
            }
        }
        return false;
    }

    @Override
    public boolean resetPassword(int userId, String newPassword) {
        // Encode and update password (admin function, no verification needed)
        String encodedPassword = passwordEncoder.encode(newPassword);
        return userRepository.updatePassword(userId, encodedPassword);
    }

    @Override
    public boolean authenticateUser(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Check if user is active and password matches
            return user.isActive() && passwordEncoder.matches(password, user.getPassword());
        }
        return false;
    }

    @Override
    public boolean isUsernameExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    @Override
    public boolean isEmailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Override
    public int countTotalUsers() {
        return userRepository.countUsers();
    }

    @Override
    public int countUsersByRole(String role) {
        return userRepository.countUsersByRole(role);
    }
}
package com.recipeplatform.service;

import com.recipeplatform.model.User;
import com.recipeplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityService activityService;

    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email is already registered. Please login or use another email.");
        }
        // Force regular registrations to USER role
        user.setRole("USER");
        user.setStatus("ACTIVE");
        User savedUser = userRepository.save(user);
        activityService.logActivity(savedUser, "Registered on the platform");
        return savedUser;
    }

    public User login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (!user.getPassword().equals(password)) {
                return null;
            }
            if ("INACTIVE".equalsIgnoreCase(user.getStatus())) {
                throw new IllegalStateException("Your account has been deactivated. Please contact the administrator.");
            }
            activityService.logActivity(user, "Logged in to the platform");
            return user;
        }
        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User updateUser(Long id, User updatedUser) {
        return userRepository.findById(id).map(user -> {
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
                user.setPassword(updatedUser.getPassword());
            }
            user.setRole(updatedUser.getRole());
            user.setStatus(updatedUser.getStatus());
            return userRepository.save(user);
        }).orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public long countAllUsers() {
        return userRepository.count();
    }
}

package org.example.financeapp.service;

import org.example.financeapp.model.User;
import org.example.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User updateUserCurrency(String username, String currency) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
        user.setCurrency(currency);
        return userRepository.save(user);
    }
}

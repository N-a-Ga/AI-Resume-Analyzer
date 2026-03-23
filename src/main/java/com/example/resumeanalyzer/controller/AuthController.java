package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.model.UserEntity;
import com.example.resumeanalyzer.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String email,
                         @RequestParam String password) {

        // ✅ Check if user already exists
        if (userRepository.findByUsername(username).isPresent()) {
            return "redirect:/signup.html?error=exists";
        }

        // ✅ Create new user
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);

        return "redirect:/login.html?signup=success";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password) {

        return userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(u -> "redirect:/dashboard.html")
                .orElse("redirect:/login.html?error=true");
    }
}
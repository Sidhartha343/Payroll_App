package com.example.demo.controller;

import com.example.demo.entity.Adminreg;
import com.example.demo.service.Adminregservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/auth")
public class Admincontroller {

    private static final Set<String> ALLOWED_EMAILS = Set.of(
        "tapaswini.nayak@inovaantage.com",
        "sukanta.jena@inovaantage.com",
        "sonali.mohanty@inovaantage.com"
    );

    @Autowired
    private Adminregservice regService; 
    

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Adminreg loginRequest) {
        String email = loginRequest.getEmailId().toLowerCase();
        String password = loginRequest.getPassword();

        if (!ALLOWED_EMAILS.contains(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                 .body("Unauthorized email. Login not allowed.");
        }

        Adminreg registeredUser = regService.findByEmail(email);
        if (registeredUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("User not registered.");
        }

        if (!registeredUser.getPassword().equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body("Invalid password.");
        }

        return ResponseEntity.ok(registeredUser);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Adminreg request) {
        String email = request.getEmailId().toLowerCase();
        String newPassword = request.getPassword();

        if (!ALLOWED_EMAILS.contains(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                 .body("Unauthorized email.");
        }

        Adminreg existing = regService.findByEmail(email);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("User not registered.");
        }

        existing.setPassword(newPassword);
        existing.setConfirmPassword(newPassword);
        regService.savereg(existing);

        return ResponseEntity.ok("Password updated successfully.");
    }
}
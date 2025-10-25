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
public class Adminregcontroller {

    private static final Set<String> ALLOWED_EMAILS = Set.of(
    		 "tapaswini.nayak@inovaantage.com",
    	     "sukanta.jena@inovaantage.com",
    	     "sonali.mohanty@inovaantage.com"
    );

    @Autowired
    private Adminregservice regservice;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Adminreg reg) {
        String email = reg.getEmailId().toLowerCase();

        // Only allow registration from 3 emails
        if (!ALLOWED_EMAILS.contains(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                 .body("Only Inovaantage admins are allowed to register.");
        }

        // Check if already registered
        Adminreg existing = regservice.findByEmail(email);
        if (existing != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                                 .body("User already registered.");
        }

        // Password match check (optional, frontend should handle too)
        if (!reg.getPassword().equals(reg.getConfirmPassword())) {
            return ResponseEntity.badRequest()
                                 .body("Password and Confirm Password do not match.");
        }

        reg.setEmailId(email);  // lowercase consistency
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(regservice.savereg(reg));
    }
}
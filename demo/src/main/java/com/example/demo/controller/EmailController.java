package com.example.demo.controller;

import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.service.EmailService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/admin")
public class EmailController {

    @Autowired
    private EmailService emailService;

    private static final SecureRandom random = new SecureRandom();

    // Store OTPs mapped to email IDs
    private static final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    // Generate random numeric OTP
    public static String generateOTP(int length) {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < length; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    @PostMapping("/forgot-password/send-mail")
    public String sendMail(@RequestParam String toEmail) {
        // Check if OTP already exists for this email
        String otp = otpStorage.get(toEmail);
        if (otp == null) {
            otp = generateOTP(6);
            otpStorage.put(toEmail, otp); // store OTP for this email
        }

        emailService.sendSimpleEmail(
            toEmail,
            "One-Time Password (OTP) for Payroll Password Recovery",
            "Your OTP is: " + otp
        );

        return "Mail Sent!";
    }

    @PostMapping("/forgot-password/verify-otp")
    public String verifyOtp(@RequestParam String toEmail, @RequestParam String otp) {
        String storedOtp = otpStorage.get(toEmail);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(toEmail);
            return "OTP Verified!";
        }
        return "Invalid OTP!";
    }
     
}
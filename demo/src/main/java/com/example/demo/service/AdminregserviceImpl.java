package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Repository.AdminRepo;
import com.example.demo.Repository.Adminregrepo;
import com.example.demo.entity.Admin;
import com.example.demo.entity.Adminreg;   

@Service
public class AdminregserviceImpl implements Adminregservice {

    @Autowired
    private Adminregrepo adminregRepository;
    
    @Autowired
    private AdminRepo adminRepository;

    @Override
    public Adminreg findByEmail(String email) {
        return adminregRepository.findByEmailId(email);
    }

    @Override
    public Adminreg savereg(Adminreg reg) {
        Adminreg savedReg = adminregRepository.save(reg);

        Admin admin = new Admin();
        admin.setEmailId(savedReg.getEmailId());
        admin.setPassword(savedReg.getPassword());
        admin.setRole("ADMIN");
        admin.setActive(true);
        admin.setCreatedAt(LocalDate.now());
        admin.setUpdatedAt(LocalDate.now());
        admin.setLastLogin(LocalDate.now()); 

        adminRepository.save(admin); 

        return savedReg;  
    }

}
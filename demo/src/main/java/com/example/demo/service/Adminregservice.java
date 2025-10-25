package com.example.demo.service;


import com.example.demo.entity.Adminreg;


public interface Adminregservice {

	Adminreg findByEmail(String email);
    Adminreg savereg(Adminreg reg);
	
}
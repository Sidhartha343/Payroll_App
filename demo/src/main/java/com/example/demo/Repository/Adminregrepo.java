package com.example.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Adminreg;

@Repository
public interface Adminregrepo extends JpaRepository<Adminreg, Integer>
{ 
	 Adminreg findByEmailId(String emailId); 
}
package com.example.demo.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.dto.Salaryinforequestdto;
import com.example.demo.entity.SalaryInfo;
import com.example.demo.service.Salaryinfoservice;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/salaryinfo")
public class Salaryinfocontroller {

	          
	        @Autowired     
	        private Salaryinfoservice infoservice;  
	        
	        @PostMapping("/saveinfo")
	        public ResponseEntity<SalaryInfo> savesalaryinformantion(@RequestBody Salaryinforequestdto info) {
	            return ResponseEntity.status(HttpStatus.CREATED).body(infoservice.saveSalaryInfo(info));
	        }

	        
	        @GetMapping("/getalldetails/salary_info")
	        public ResponseEntity<List<SalaryInfo>> getfetchsalaryinfo()
	        {
	        	return ResponseEntity.status(HttpStatus.ACCEPTED).body(infoservice.getallsalaryinfoemployee());
	        }
	        
	        @DeleteMapping("/delete_salary_info_by_email")
	        public ResponseEntity<?> deleteSalaryINFORMATIONByEmail(@RequestParam String email) {
	            boolean deleted = infoservice.deleteSalaryINFOByEmail(email); 
	            if (deleted) {
	                return ResponseEntity.ok("Salary record(s) deleted successfully.");
	            } else {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                     .body("No records found for the given email.");
	            }
	        }
	       
}
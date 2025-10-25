package com.example.demo.controller;

import java.util.Calendar;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Employee;
import com.example.demo.entity.Salary;
import com.example.demo.service.PayrollService;
import com.example.demo.Repository.EmployeeRepository;
import com.example.demo.Repository.SalaryRepository;
import com.example.demo.dto.SalaryRequestDTO;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/payroll")
public class PayrollController {

    @Autowired
    private PayrollService payrollService;

    @Autowired
    private SalaryRepository salaryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Generate new salary
    @PostMapping("/generate")
    public ResponseEntity<?> generatePayroll(@RequestBody SalaryRequestDTO dto) {
        String email = dto.getEmail();

        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));

        Calendar cal = Calendar.getInstance();
        cal.setTime(dto.getMonthOfSalary());
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);

        boolean exists = salaryRepository.existsByEmployeeAndMonth(employee, month, year);
        if (exists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Salary already exists for employee: " + email + " for " + month + "/" + year);
        }

        Salary salary = payrollService.generatePayroll(
                employee,
                dto.getBasicSalary(),
                dto.getTaxDeductions(),
                dto.getBonuses(),
                dto.getProfessionalTax(),
                dto.getProvidentFund(),
                dto.getWorkingDays(),
                dto.getLopDays(),
                dto.getWfhDays(),
                dto.getHalfDays(),
                dto.getDearnessAllowance(),
                dto.getHouseRentAllowance(),
                dto.getProfessionalDevelopment(),
                dto.getOtherAllowance(),
                dto.getIncentive(),
                dto.getMonthOfSalary()
        );

        return ResponseEntity.ok(salary);
    }

    // Get payroll by employee ID
    @GetMapping(value = "/employee/{employeeId}", produces = "application/json")
    public ResponseEntity<List<Salary>> getPayrollByEmployeeId(@PathVariable String employeeId) {
        List<Salary> salaries = payrollService.getPayrollByEmployeeId(employeeId);
        return ResponseEntity.ok(salaries);
    }

    // Get all salary records
    @GetMapping("/employees/salary")
    public ResponseEntity<List<Salary>> getAllSalaries() {
        return ResponseEntity.ok(payrollService.getallsalary());
    }

    // Update or create salary by email
    @PutMapping("/update_salary_by_email")
    public ResponseEntity<List<Salary>> updateEmployeeByEmail(@RequestBody SalaryRequestDTO request) {
        String email = request.getEmail();
        System.out.println("Updating salary for email: " + email);

        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));

        payrollService.updateOrCreatePayroll(
                employee,
                request.getBasicSalary(),
                request.getTaxDeductions(),
                request.getBonuses(),
                request.getProfessionalTax(),
                request.getProvidentFund(),
                request.getWorkingDays(),
                request.getLopDays(),
                request.getMonthOfSalary(),
                request.getWfhDays(),
                request.getHalfDays(),
                request.getDearnessAllowance(),
                request.getHouseRentAllowance(),
                request.getProfessionalDevelopment(),
                request.getOtherAllowance(),
                request.getIncentive()
        );

        List<Salary> salaries = payrollService.getPayrollByEmployeeId(employee.getEmployeeId());
        return ResponseEntity.ok(salaries);
    }

    // Delete salary by email
    @DeleteMapping("/delete_by_email")
    public ResponseEntity<?> deleteSalaryByEmail(@RequestParam String email) {
        boolean deleted = payrollService.deleteSalaryByEmail(email);
        if (deleted) {
            return ResponseEntity.ok("Salary record(s) deleted successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No records found for the given email.");
        }
    }
}
package com.example.demo.service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Repository.EmployeeRepository;
import com.example.demo.Repository.SalaryRepository;
import com.example.demo.entity.Employee;
import com.example.demo.entity.Salary;

import jakarta.transaction.Transactional;

@Service
public class PayrollService {

    @Autowired
    private SalaryRepository salaryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Salary calculation logic
    public double calculateNetSalary(Salary salary) {
        double basicSalary = salary.getBasicSalary();
        double bonuses = salary.getBonuses();
        double providentFund = salary.getProvidentFund();
        double professionalTax = salary.getProfessionalTax();
        double taxDeductions = salary.getTaxDeductions();
        double workingDays = salary.getWorkingDays();
        double lopDays = salary.getLopDays();
        double wfhDays = salary.getWfhDays();
        double halfDays = salary.getHalfDays();

        double da = salary.getDearnessAllowance();
        double hra = salary.getHouseRentAllowance();
        double pd = salary.getProfessionalDevelopment();
        double oa = salary.getOtherAllowance();
        double incentive = salary.getIncentive();

        double lopDeductionAmount = 0.0;
        if (workingDays > 0) {
            double perDaySalary = basicSalary / workingDays;
            lopDeductionAmount += perDaySalary * lopDays;
            lopDeductionAmount += (perDaySalary * 0.5) * halfDays;
            lopDeductionAmount += (perDaySalary * 0.33) * wfhDays;
        }

        double adjustedBasicSalary = basicSalary - lopDeductionAmount;

        // Total earnings include all allowances
        double totalEarnings = adjustedBasicSalary + bonuses + da + hra + pd + oa;

        // Incentive only if attendance >= 90%
        double attendanceRate = ((workingDays - lopDays - (halfDays * 0.5) - (wfhDays * 0.33)) / workingDays) * 100;
        if (attendanceRate >= 90) {
            totalEarnings += incentive;
        }

        double totalDeductions = providentFund + professionalTax + taxDeductions;

        double netSalary = totalEarnings - totalDeductions;
        return Math.round(netSalary * 100.0) / 100.0;
    }

    @Transactional
    public Salary generatePayroll(Employee employee,
                                  double basicSalary,
                                  double taxDeductions,
                                  double bonuses,
                                  double professionalTax,
                                  double providentFund,
                                  int workingDays,
                                  int lopDays,
                                  int wfhDays,
                                  int halfDays,
                                  double da,
                                  double hra,
                                  double pd,
                                  double oa,
                                  double incentive,
                                  Date monthOfSalary) {

        Salary salary = new Salary();
        salary.setEmployee(employee);
        salary.setBasicSalary(basicSalary);
        salary.setTaxDeductions(taxDeductions);
        salary.setBonuses(bonuses);
        salary.setProfessionalTax(professionalTax);
        salary.setProvidentFund(providentFund);
        salary.setWorkingDays(workingDays);
        salary.setLopDays(lopDays);
        salary.setWfhDays(wfhDays);
        salary.setHalfDays(halfDays);
        salary.setDearnessAllowance(da);
        salary.setHouseRentAllowance(hra);
        salary.setProfessionalDevelopment(pd);
        salary.setOtherAllowance(oa);
        salary.setIncentive(incentive);
        salary.setMonthOfSalary(monthOfSalary != null ? monthOfSalary : new Date());

        double netSalary = calculateNetSalary(salary);
        salary.setNetSalary(netSalary);

        return salaryRepository.save(salary);
    }

    public List<Salary> getPayrollByEmployeeId(String employeeId) {
        return salaryRepository.findByEmployeeEmployeeId(employeeId);
    }

    public List<Salary> getallsalary() {
        return salaryRepository.findAll();
    }

    @Transactional
    public Salary updateOrCreatePayroll(Employee employee,
                                        double basicSalary,
                                        double taxDeductions,
                                        double bonuses,
                                        double professionalTax,
                                        double providentFund,
                                        int workingDays,
                                        int lopDays,
                                        Date monthOfSalary,
                                        int wfhDays,
                                        int halfDays,
                                        double da,
                                        double hra,
                                        double pd,
                                        double oa,
                                        double incentive) {

        Calendar cal = Calendar.getInstance();
        cal.setTime(monthOfSalary);
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);

        Salary salary = salaryRepository.findByEmployeeAndMonth(employee, month, year)
                .stream()
                .findFirst()
                .orElse(new Salary());

        salary.setEmployee(employee);
        salary.setBasicSalary(basicSalary);
        salary.setTaxDeductions(taxDeductions);
        salary.setBonuses(bonuses);
        salary.setProfessionalTax(professionalTax);
        salary.setProvidentFund(providentFund);
        salary.setWorkingDays(workingDays);
        salary.setLopDays(lopDays);
        salary.setWfhDays(wfhDays);
        salary.setHalfDays(halfDays);
        salary.setDearnessAllowance(da);
        salary.setHouseRentAllowance(hra);
        salary.setProfessionalDevelopment(pd);
        salary.setOtherAllowance(oa);
        salary.setIncentive(incentive);
        salary.setMonthOfSalary(monthOfSalary);

        double netSalary = calculateNetSalary(salary);
        salary.setNetSalary(netSalary);

        return salaryRepository.save(salary);
    }

    public boolean deleteSalaryByEmail(String email) {
        Optional<Employee> optionalEmployee = employeeRepository.findByEmail(email);
        if (optionalEmployee.isEmpty()) {
            return false;
        }

        Employee employee = optionalEmployee.get();
        List<Salary> salaryList = salaryRepository.findByEmployeeEmployeeId(employee.getEmployeeId());

        if (!salaryList.isEmpty()) {
            salaryRepository.deleteAll(salaryList);
            return true;
        }

        return false;
    }
}
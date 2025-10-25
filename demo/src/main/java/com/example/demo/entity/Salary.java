package com.example.demo.entity;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(
    name = "salary",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "month_of_salary"})
)
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int salaryId;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    @JsonIgnore
    private Employee employee;

    private double basicSalary;
    private double taxDeductions;
    private double bonuses;
    private double netSalary;
    private int workingDays;
    private int lopDays;
    private double professionalTax;
    private double providentFund;
    private int wfhDays;
    private int halfDays;

    // Added new fields
    private double dearnessAllowance;           // DA
    private double houseRentAllowance;          // HRA
    private double professionalDevelopment;     // PDA
    private double otherAllowance;              // OA
    private double incentive;                   // Conditional incentive

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date monthOfSalary;

    public Salary() {}

    public Salary(int salaryId, Employee employee, double basicSalary, double taxDeductions, double bonuses,
                  double netSalary, int workingDays, int lopDays, int wfhDays, int halfDays,
                  double professionalTax, double providentFund,
                  double dearnessAllowance, double houseRentAllowance,
                  double professionalDevelopment, double otherAllowance, double incentive,
                  Date monthOfSalary) {
        this.salaryId = salaryId;
        this.employee = employee;
        this.basicSalary = basicSalary;
        this.taxDeductions = taxDeductions;
        this.bonuses = bonuses;
        this.netSalary = netSalary;
        this.workingDays = workingDays;
        this.lopDays = lopDays;
        this.wfhDays = wfhDays;
        this.halfDays = halfDays;
        this.professionalTax = professionalTax;
        this.providentFund = providentFund;
        this.dearnessAllowance = dearnessAllowance;
        this.houseRentAllowance = houseRentAllowance;
        this.professionalDevelopment = professionalDevelopment;
        this.otherAllowance = otherAllowance;
        this.incentive = incentive;
        this.monthOfSalary = monthOfSalary;
    }

    //            --- Getters and Setters ---
    public int getSalaryId() { return salaryId; }
    public void setSalaryId(int salaryId) { this.salaryId = salaryId; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public double getTaxDeductions() { return taxDeductions; }
    public void setTaxDeductions(double taxDeductions) { this.taxDeductions = taxDeductions; }

    public double getBonuses() { return bonuses; }
    public void setBonuses(double bonuses) { this.bonuses = bonuses; }

    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }

    public int getWorkingDays() { return workingDays; }
    public void setWorkingDays(int workingDays) { this.workingDays = workingDays; }

    public int getLopDays() { return lopDays; }
    public void setLopDays(int lopDays) { this.lopDays = lopDays; }

    public double getProfessionalTax() { return professionalTax; }
    public void setProfessionalTax(double professionalTax) { this.professionalTax = professionalTax; }

    public double getProvidentFund() { return providentFund; }
    public void setProvidentFund(double providentFund) { this.providentFund = providentFund; }

    public int getWfhDays() { return wfhDays; }
    public void setWfhDays(int wfhDays) { this.wfhDays = wfhDays; }

    public int getHalfDays() { return halfDays; }
    public void setHalfDays(int halfDays) { this.halfDays = halfDays; }

    public double getDearnessAllowance() { return dearnessAllowance; }
    public void setDearnessAllowance(double dearnessAllowance) { this.dearnessAllowance = dearnessAllowance; }

    public double getHouseRentAllowance() { return houseRentAllowance; }
    public void setHouseRentAllowance(double houseRentAllowance) { this.houseRentAllowance = houseRentAllowance; }

    public double getProfessionalDevelopment() { return professionalDevelopment; }
    public void setProfessionalDevelopment(double professionalDevelopment) { this.professionalDevelopment = professionalDevelopment; }

    public double getOtherAllowance() { return otherAllowance; }
    public void setOtherAllowance(double otherAllowance) { this.otherAllowance = otherAllowance; }

    public double getIncentive() { return incentive; }
    public void setIncentive(double incentive) { this.incentive = incentive; }

    public Date getMonthOfSalary() { return monthOfSalary; }
    public void setMonthOfSalary(Date monthOfSalary) { this.monthOfSalary = monthOfSalary; }

    public String getEmail() {
        return this.employee != null ? this.employee.getEmail() : null;
    }

    // Transient calculation methods (same as before)
    @Transient
    public double getPaidDays() {
        double paidDays = workingDays - lopDays;
        paidDays -= (halfDays * 0.5);
        paidDays -= (wfhDays * 0.33);
        return paidDays < 0 ? 0 : paidDays;
    }

    @Transient
    public double calculateAverageSalary() {
        double paidDays = getPaidDays();
        if (paidDays <= 0) return 0.0;
        return netSalary / paidDays;
    }

    @Transient
    public double getOutstandingSalary() {
        double paidDays = getPaidDays();
        if (paidDays <= 0 || workingDays <= 0) return 0.0;

        double grossPayable = ((basicSalary + bonuses) / workingDays) * paidDays;
        double totalDeductions = taxDeductions + professionalTax + providentFund;
        double expectedNetSalary = grossPayable - totalDeductions;

        return Math.abs(expectedNetSalary - netSalary);
    }
}
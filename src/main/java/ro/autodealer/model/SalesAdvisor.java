package ro.autodealer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import ro.autodealer.model.enums.AdvisorDepartment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_advisors")
public class SalesAdvisor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "employee_code", nullable = false, unique = true, length = 20)
    private String employeeCode;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "department", nullable = false, length = 30)
    private AdvisorDepartment department;

    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionRate;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "salesAdvisor")
    private List<TestDrive> testDrives = new ArrayList<>();

    @OneToMany(mappedBy = "salesAdvisor")
    private List<SaleContract> saleContracts = new ArrayList<>();

    public SalesAdvisor() {
    }

    public SalesAdvisor(String fullName, String employeeCode, String email,
                        AdvisorDepartment department, BigDecimal commissionRate) {
        this.fullName = fullName;
        this.employeeCode = employeeCode;
        this.email = email;
        this.department = department;
        this.commissionRate = commissionRate;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AdvisorDepartment getDepartment() {
        return department;
    }

    public void setDepartment(AdvisorDepartment department) {
        this.department = department;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<TestDrive> getTestDrives() {
        return testDrives;
    }

    public void setTestDrives(List<TestDrive> testDrives) {
        this.testDrives = testDrives;
    }

    public List<SaleContract> getSaleContracts() {
        return saleContracts;
    }

    public void setSaleContracts(List<SaleContract> saleContracts) {
        this.saleContracts = saleContracts;
    }
}

package com.certed.trainerbackend.entity;

import jakarta.persistence.*;

import java.util.Set;
import java.util.HashSet;
import com.certed.trainerbackend.entity.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "employee",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_employee_email",
            columnNames = "email"
        ),
        @UniqueConstraint(
            name = "uk_employee_emp_code",
            columnNames = "emp_code"
        )
    }
)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", length = 100)
    private String name;

@Enumerated(EnumType.STRING)
@Column(name = "account_status", nullable = false)
private AccountStatus accountStatus = AccountStatus.INACTIVE;

    // =====================================================
    // EMAIL UNIQUE
    // =====================================================

    @Column(
        name = "email",
        length = 150,
        unique = true,
        nullable = false
    )
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "department_id")
    private Integer departmentId;

    // =====================================================
    // AUTO GENERATED EMPLOYEE CODE
    // =====================================================

    @Column(
        name = "emp_code",
        length = 30,
        unique = true
    )
    private String empCode;

    @Column(name = "experience", length = 50)
    private String experience;

    @Column(
        name = "salary",
        precision = 12,
        scale = 2
    )
    private BigDecimal salary;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "remark", length = 255)
    private String remark;


    // Employee page permissions
@ElementCollection(fetch = FetchType.EAGER)
@CollectionTable(
    name = "employee_permissions",
    joinColumns = @JoinColumn(name = "employee_id")
)
@Column(name = "permission_path", nullable = false)
private Set<String> permissions = new HashSet<>();

    // =====================================================
    // DEFAULT CONSTRUCTOR
    // =====================================================

public AccountStatus getAccountStatus() {
    return accountStatus;
}

public void setAccountStatus(AccountStatus accountStatus) {
    this.accountStatus = accountStatus;
}

    public Employee() {
    }

    // =====================================================
    // GETTERS & SETTERS
    // =====================================================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getEmpCode() {
        return empCode;
    }

    public void setEmpCode(String empCode) {
        this.empCode = empCode;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRemark() {
        return remark;
    }

    public Set<String> getPermissions() {
    return permissions;
}

public void setPermissions(Set<String> permissions) {
    this.permissions = permissions != null
            ? new HashSet<>(permissions)
            : new HashSet<>();
}

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
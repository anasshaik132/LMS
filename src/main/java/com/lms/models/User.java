package com.lms.models;

import java.time.LocalDateTime;

/**
 * User model representing both Librarian and Student users
 */
public class User {
    private int id;
    private String name;
    private String rollNo;
    private String email;
    private String mobile;
    private String password; // Hashed password
    private String department;
    private String role; // "Librarian" or "Student"
    private LocalDateTime createdAt;

    public User() {
    }

    public User(String name, String rollNo, String email, String mobile, String password, String department, String role) {
        this.name = name;
        this.rollNo = rollNo;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
        this.department = department;
        this.role = role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}


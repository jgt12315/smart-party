package com.smartparty.user;

import jakarta.persistence.*;

@Entity
@Table(name = "users",
       indexes = {
           @Index(name = "idx_users_branch", columnList = "branch"),
           @Index(name = "idx_users_politic", columnList = "politic"),
           @Index(name = "idx_users_major", columnList = "major"),
           @Index(name = "idx_users_class", columnList = "className")
       })
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String name;

    @Column(name = "password")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String passwordHash;

    private String role; // USER/ADMIN
    private String branch; // 党支部1-4
    @Column(unique = true)
    private String studentNumberHash; // 学号加密存储（SHA-256）
    private String className;
    private String major;
    private String politic; // 无/积极分子/发展对象/预备党员
    private boolean profileCompleted;
    private boolean deactivated;
    private String deactivatedAt;
    private String registeredAt;
    private String lastLoginAt;
    private String contact;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    // Alias for setPasswordHash to simplify usage in controller
    public void setPassword(String password) { this.passwordHash = password; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getStudentNumberHash() { return studentNumberHash; }
    public void setStudentNumberHash(String studentNumberHash) { this.studentNumberHash = studentNumberHash; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getPolitic() { return politic; }
    public void setPolitic(String politic) { this.politic = politic; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
    public boolean isDeactivated() { return deactivated; }
    public void setDeactivated(boolean deactivated) { this.deactivated = deactivated; }
    public String getDeactivatedAt() { return deactivatedAt; }
    public void setDeactivatedAt(String deactivatedAt) { this.deactivatedAt = deactivatedAt; }
    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public String getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(String lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}

package com.smartparty.auth;

public class AuthResponse {
    private String token;
    private String username;
    private String role;
    private Long userId;
    private boolean profileCompleted;
    private String name;
    private String major;
    private String className;

    public AuthResponse(String token, String username, String role, Long userId, boolean profileCompleted) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.userId = userId;
        this.profileCompleted = profileCompleted;
    }

    public AuthResponse(String token, String username, String role, Long userId, boolean profileCompleted, String name, String major, String className) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.userId = userId;
        this.profileCompleted = profileCompleted;
        this.name = name;
        this.major = major;
        this.className = className;
    }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getUserId() { return userId; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public String getName() { return name; }
    public String getMajor() { return major; }
    public String getClassName() { return className; }
}

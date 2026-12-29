package com.naafiu.cafeshop.model;

public class User {
    public enum Role { ADMIN, MANAGER, BARISTA }

    private final String username;
    private final String fullName;
    private String passwordHash;
    private final Role role;
    private final String securityQuestion;
    private final String securityAnswerHash;

    public User(
            String username,
            String fullName,
            String passwordHash,
            Role role,
            String securityQuestion,
            String securityAnswerHash) {
        this.username = username.trim().toLowerCase();
        this.fullName = fullName.trim();
        this.passwordHash = passwordHash;
        this.role = role;
        this.securityQuestion = securityQuestion.trim();
        this.securityAnswerHash = securityAnswerHash;
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public String getSecurityQuestion() { return securityQuestion; }
    public String getSecurityAnswerHash() { return securityAnswerHash; }
}

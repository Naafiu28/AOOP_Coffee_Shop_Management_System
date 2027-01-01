package com.naafiu.cafeshop.model;

import java.util.Locale;

public record User(String username, String fullName, String passwordHash, Role role, String question, String answerHash) {
    public enum Role {
        ADMIN("Admin"), MANAGER("Manager"), BARISTA("Barista");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        /** Baristas sell. Only managers and admins change the menu or see the takings. */
        public boolean canManage() {
            return this != BARISTA;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public User {
        username = username.trim().toLowerCase(Locale.ROOT);
        fullName = fullName.trim();
    }

    public User withPassword(String newHash) {
        return new User(username, fullName, newHash, role, question, answerHash);
    }
}

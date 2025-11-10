package org.example.model;

import java.io.Serializable;

public class User implements Serializable {
    private final String login;
    private final int passwordHash;
    private final Role role = Role.ADMIN;

    public enum Role { ADMIN } ;

    public User(String login, String password) {
        this.login = login;
        this.passwordHash = password.hashCode();
    }

    public String getLogin() {
        return login;
    }
    public Role getRole() {
        return role;
    }

    public boolean checkPassword(String password) {
        return password.hashCode() == passwordHash;
    }

    @Override
    public String toString() {
        return "User: " + login + " (ADMIN)";
    }
}
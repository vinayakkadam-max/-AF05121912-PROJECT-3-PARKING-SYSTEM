package com.parkease.service;

import com.parkease.dao.UserDAO;
import com.parkease.model.User;

/**
 * UserService — Registration and authentication business logic.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public int register(String name, String email, String password, String phone) {
        if (name == null || name.isBlank())     { System.out.println("  [!] Name is required.");     return -1; }
        if (email == null || !email.contains("@")) { System.out.println("  [!] Invalid email.");     return -1; }
        if (password == null || password.length() < 4) { System.out.println("  [!] Password too short."); return -1; }

        User u = new User();
        u.setFullName(name.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setPassword(password);   // hash in production
        u.setPhone(phone);
        u.setRole("user");

        int id = userDAO.register(u);
        if (id > 0) System.out.println("  [✓] Registered successfully! User ID: " + id);
        return id;
    }

    public User login(String email, String password) {
        User u = userDAO.login(email.trim().toLowerCase(), password);
        if (u == null) System.out.println("  [!] Invalid credentials.");
        return u;
    }
}

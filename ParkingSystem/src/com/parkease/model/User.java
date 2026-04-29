package com.parkease.model;

/**
 * Model class representing a registered user.
 */
public class User {
    private int    userId;
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String role;   // "user" or "admin"

    public User() {}

    public User(int userId, String fullName, String email, String phone, String role) {
        this.userId   = userId;
        this.fullName = fullName;
        this.email    = email;
        this.phone    = phone;
        this.role     = role;
    }

    // --- Getters & Setters ---
    public int    getUserId()            { return userId;   }
    public void   setUserId(int id)      { this.userId = id; }

    public String getFullName()          { return fullName; }
    public void   setFullName(String n)  { this.fullName = n; }

    public String getEmail()             { return email;    }
    public void   setEmail(String e)     { this.email = e;  }

    public String getPassword()          { return password; }
    public void   setPassword(String p)  { this.password = p; }

    public String getPhone()             { return phone;    }
    public void   setPhone(String p)     { this.phone = p;  }

    public String getRole()              { return role;     }
    public void   setRole(String r)      { this.role = r;   }

    public boolean isAdmin()             { return "admin".equals(role); }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) — %s", userId, fullName, email, role);
    }
}

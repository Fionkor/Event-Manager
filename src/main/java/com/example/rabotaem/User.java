package com.example.rabotaem;

public class User {
    private String username;
    private String password;
    private Role role;

    public User() {
        this.role = Role.GUEST;
    }

    public boolean register(String username, String password) {
        try {

            ValidationUtils.validateUsername(username);
            ValidationUtils.validatePassword(password);

            this.username = username.trim();
            this.password = password;
            this.role = Role.USER;

            if ("Fion_kor".equals(this.username)) {
                this.role = Role.ADMIN;
            }

            return true;
        } catch (AppException e) {
            Logger.logError("Помилка реєстрації: " + e.getMessage());
            return false;
        } catch (Exception e) {
            Logger.logError("Невідома помилка реєстрації", e);
            return false;
        }
    }

    public String getNameOfUser() {
        return username != null ? username : "Гість";
    }

    public boolean login(String username, String password) {
        if (this.username == null) return false;
        return this.username.equals(username) && this.password.equals(password);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public Role getRole() {
        return role;
    }

    public boolean isUserOrAdmin() {
        return role == Role.USER || role == Role.ADMIN;
    }

    public boolean isGuest() {
        return role == Role.GUEST;
    }

    public String getPassword() {
        return password;
    }

    public boolean isFionKorAdmin() {
        return isAdmin() && "Fion_kor".equals(this.username);
    }

    public void logout() {
        this.username = null;
        this.password = null;
        this.role = Role.GUEST;
    }
}
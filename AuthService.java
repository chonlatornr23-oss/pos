package com.example.pos;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    public boolean login(String username, String password) {
        if (!userDAO.login(username, password)) return false;
        currentUser = userDAO.findByUsername(username);
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() { return currentUser; }
    public boolean hasRole(Role role) { return currentUser != null && currentUser.getRole() == role; }
}

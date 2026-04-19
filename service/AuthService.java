package service;

import model.User;
import storage.UserStorageInterface;

public class AuthService {
    private UserStorageInterface userStorage;
    private User currentUser;

    public AuthService(UserStorageInterface userStorage) {
        this.userStorage = userStorage;
    }

    public boolean login(String username, String password) {
        User user = userStorage.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == model.Role.ADMIN;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
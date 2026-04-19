package storage;

import model.User;

public interface UserStorageInterface {
    User findByUsername(String username);
    void addUser(User user);
}
package storage;

import model.User;
import model.Role;

import java.io.*;
import java.util.*;

public class UserStorage implements UserStorageInterface{
    private static final String fileName = "users.txt";
    private List<User> users = new ArrayList<>();
    private int nextId = 1;

    public UserStorage() {
        loadFromFile();
        if (!users.isEmpty()) {
            nextId = users.stream().mapToInt(User::getId).max().getAsInt() + 1;
        }

        if (users.isEmpty()) {
            User admin = new User(nextId++, "admin", "admin", Role.ADMIN);
            users.add(admin);
            saveToFile();
        }
    }

    private void loadFromFile() {
        File file = new File(fileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    User user = User.fromFileLine(line);
                    users.add(user);
                } catch (Exception e) {
                    System.out.println("Skipping invalid user line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (User user : users) {
                writer.write(user.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public User findByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public void addUser(User user) {
        user.setId(nextId++);
        users.add(user);
        saveToFile();
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
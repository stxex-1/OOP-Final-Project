package model;

public class User {
    private int id;
    private String username;
    private String password;
    private Role role;

    public User(int id, String username, String password, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String toFileLine() {
        return String.format("%d|%s|%s|%s", id, username, password, role.name());
    }

    public static User fromFileLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid user line: " + line);
        }
        int id = Integer.parseInt(parts[0]);
        String username = parts[1];
        String password = parts[2];
        Role role = Role.valueOf(parts[3]);
        return new User(id, username, password, role);
    }
}
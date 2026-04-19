package ui;

import model.Role;
import model.User;
import storage.UserStorageInterface;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegistrationFrame extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton cancelButton;

    private UserStorageInterface userStorage;

    public RegistrationFrame(JFrame parent, UserStorageInterface userStorage) {
        super(parent, "Register New User", true);
        this.userStorage = userStorage;

        setSize(350, 220);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
        setupActions();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Confirm:"), gbc);
        confirmPasswordField = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(confirmPasswordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        registerButton = new JButton("Register");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void setupActions() {
        registerButton.addActionListener((ActionEvent e) -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmPasswordField.getPassword());

            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Username cannot be empty.",
                        "Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Password cannot be empty.",
                        "Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirm)) {
                JOptionPane.showMessageDialog(this,
                        "Passwords do not match.",
                        "Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (userStorage.findByUsername(username) != null) {
                JOptionPane.showMessageDialog(this,
                        "Username already taken.",
                        "Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            User newUser = new User(0, username, password, Role.USER);
            userStorage.addUser(newUser);
            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can now log in.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        cancelButton.addActionListener((ActionEvent e) -> dispose());
    }
}
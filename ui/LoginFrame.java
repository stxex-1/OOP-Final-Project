package ui;

import model.User;
import service.AuthService;
import service.LibraryService;
import storage.ItemStorage;
import storage.UserStorageInterface;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    private AuthService authService;
    private UserStorageInterface userStorage;
    private LibraryService libraryService;
    private ItemStorage itemStorage;

    public LoginFrame(AuthService authService, UserStorageInterface userStorage,
                      LibraryService libraryService, ItemStorage itemStorage) {
        this.authService = authService;
        this.userStorage = userStorage;
        this.libraryService = libraryService;
        this.itemStorage = itemStorage;

        setTitle("Library Manager - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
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

        JLabel titleLabel = new JLabel("Welcome to Library Manager", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);

        passwordField.addActionListener(e -> loginButton.doClick());
    }

    private void setupActions() {
        loginButton.addActionListener((ActionEvent e) -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Username and password cannot be empty.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (authService.login(username, password)) {
                JOptionPane.showMessageDialog(this,
                        "Login successful! Hello, " + username + "!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                this.dispose(); // закрываем окно входа
                MainFrame mainFrame = new MainFrame(authService, libraryService, itemStorage);
                mainFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        });
    }
}
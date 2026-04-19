package ui;

import model.Book;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class BookDialog extends JDialog {
    private JTextField titleField;
    private JTextField authorField;
    private JTextField yearField;
    private JButton okButton;
    private JButton cancelButton;

    private boolean confirmed = false;
    private Book book;

    public BookDialog(JFrame parent, String title) {
        this(parent, title, null);
    }

    public BookDialog(JFrame parent, String title, Book existingBook) {
        super(parent, title, true);
        this.book = existingBook;

        setSize(350, 200);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();

        if (existingBook != null) {
            titleField.setText(existingBook.getTitle());
            authorField.setText(existingBook.getAuthor());
            yearField.setText(String.valueOf(existingBook.getYear()));
        }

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
        mainPanel.add(new JLabel("Title:"), gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Author:"), gbc);
        authorField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(authorField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Year:"), gbc);
        yearField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(yearField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        okButton = new JButton("OK");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void setupActions() {
        okButton.addActionListener((ActionEvent e) -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });

        cancelButton.addActionListener((ActionEvent e) -> dispose());
    }

    private boolean validateInput() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String author = authorField.getText().trim();
        if (author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Author cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String yearStr = yearField.getText().trim();
        if (yearStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Year cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            int year = Integer.parseInt(yearStr);
            if (year <= 0) {
                JOptionPane.showMessageDialog(this, "Year must be positive.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getTitle() {
        return titleField.getText().trim();
    }

    public String getAuthor() {
        return authorField.getText().trim();
    }

    public int getYear() {
        return Integer.parseInt(yearField.getText().trim());
    }
}
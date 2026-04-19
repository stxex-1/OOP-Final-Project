package ui;

import model.Magazine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MagazineDialog extends JDialog {
    private JTextField titleField;
    private JTextField issueField;
    private JButton okButton;
    private JButton cancelButton;

    private boolean confirmed = false;
    private Magazine magazine;

    public MagazineDialog(JFrame parent, String title) {
        this(parent, title, null);
    }

    public MagazineDialog(JFrame parent, String title, Magazine existingMagazine) {
        super(parent, title, true);
        this.magazine = existingMagazine;

        setSize(350, 160);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();

        if (existingMagazine != null) {
            titleField.setText(existingMagazine.getTitle());
            issueField.setText(String.valueOf(existingMagazine.getIssueNumber()));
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
        mainPanel.add(new JLabel("Issue number:"), gbc);
        issueField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(issueField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        okButton = new JButton("OK");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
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

        String issueStr = issueField.getText().trim();
        if (issueStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Issue number cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            int issue = Integer.parseInt(issueStr);
            if (issue <= 0) {
                JOptionPane.showMessageDialog(this, "Issue number must be positive.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Issue number must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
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

    public int getIssueNumber() {
        return Integer.parseInt(issueField.getText().trim());
    }
}
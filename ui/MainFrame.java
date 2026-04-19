package ui;

import model.Book;
import model.LibraryItem;
import model.Magazine;
import service.AuthService;
import service.LibraryService;
import storage.ItemStorage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

import util.DataExporter;
import util.DataImporter;
import javax.swing.JFileChooser;
import java.io.File;

public class MainFrame extends JFrame {
    private AuthService authService;
    private LibraryService libraryService;
    private ItemStorage itemStorage;

    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private JButton addBookButton;
    private JButton addMagazineButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton logoutButton;

    private JButton exportButton;
    private JButton importButton;

    public MainFrame(AuthService authService, LibraryService libraryService, ItemStorage itemStorage) {
        this.authService = authService;
        this.libraryService = libraryService;
        this.itemStorage = itemStorage;

        setTitle("Library Manager - " + authService.getCurrentUser().getUsername() +
                " (" + authService.getCurrentUser().getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        initComponents();
        setupActions();
        refreshTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Type", "Title", "Details"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(tableModel);
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        JScrollPane scrollPane = new JScrollPane(itemsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addBookButton = new JButton("Add Book");
        addMagazineButton = new JButton("Add Magazine");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        refreshButton = new JButton("Refresh");
        logoutButton = new JButton("Logout");

        exportButton = new JButton("Export CSV");
        importButton = new JButton("Import CSV");
        buttonPanel.add(exportButton);
        buttonPanel.add(importButton);

        buttonPanel.add(addBookButton);
        buttonPanel.add(addMagazineButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.SOUTH);
        exportButton.addActionListener(e -> exportData());
        importButton.addActionListener(e -> importData());

        boolean isAdmin = authService.isAdmin();
        editButton.setEnabled(isAdmin);
        deleteButton.setEnabled(isAdmin);
        if (!isAdmin) {
            editButton.setToolTipText("Only administrator can edit items");
            deleteButton.setToolTipText("Only administrator can delete items");
        }
    }

    private void setupActions() {
        addBookButton.addActionListener((ActionEvent e) -> {
            BookDialog dialog = new BookDialog(this, "Add Book");
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                try {
                    libraryService.addBook(dialog.getTitle(), dialog.getAuthor(), dialog.getYear());
                    refreshTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        addMagazineButton.addActionListener((ActionEvent e) -> {
            MagazineDialog dialog = new MagazineDialog(this, "Add Magazine");
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                try {
                    libraryService.addMagazine(dialog.getTitle(), dialog.getIssueNumber());
                    refreshTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        editButton.addActionListener((ActionEvent e) -> {
            int selectedRow = itemsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int id = (int) tableModel.getValueAt(selectedRow, 0);
            LibraryItem item = itemStorage.findById(id);

            if (item instanceof Book) {
                Book book = (Book) item;
                BookDialog dialog = new BookDialog(this, "Edit Book", book);
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    try {
                        libraryService.updateBook(id, dialog.getTitle(), dialog.getAuthor(), dialog.getYear());
                        refreshTable();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else if (item instanceof Magazine) {
                Magazine magazine = (Magazine) item;
                MagazineDialog dialog = new MagazineDialog(this, "Edit Magazine", magazine);
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    try {
                        libraryService.updateMagazine(id, dialog.getTitle(), dialog.getIssueNumber());
                        refreshTable();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        deleteButton.addActionListener((ActionEvent e) -> {
            int selectedRow = itemsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String type = (String) tableModel.getValueAt(selectedRow, 1);
            String title = (String) tableModel.getValueAt(selectedRow, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete \"" + title + "\"?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    libraryService.deleteItem(id);
                    refreshTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshButton.addActionListener((ActionEvent e) -> refreshTable());

        logoutButton.addActionListener((ActionEvent e) -> {
            authService.logout();
            this.dispose();

            UIMain.main(new String[0]);
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<LibraryItem> items = libraryService.getAllItems();
        for (LibraryItem item : items) {
            String type;
            String details;
            if (item instanceof Book) {
                type = "Book";
                Book b = (Book) item;
                details = b.getAuthor() + " (" + b.getYear() + ")";
            } else if (item instanceof Magazine) {
                type = "Magazine";
                Magazine m = (Magazine) item;
                details = "Issue #" + m.getIssueNumber();
            } else {
                type = "Unknown";
                details = "";
            }
            tableModel.addRow(new Object[]{item.getId(), type, item.getTitle(), details});
        }
    }
    private void exportData() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("library.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                DataExporter.exportToCSV(libraryService.getAllItems(), chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Export successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        }
    }

    private void importData() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                List<LibraryItem> imported = DataImporter.importFromCSV(chooser.getSelectedFile());
                for (LibraryItem item : imported) {
                    libraryService.addItem(item);
                }
                refreshTable();
                JOptionPane.showMessageDialog(this, "Imported " + imported.size() + " items.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage());
            }
        }
    }
}
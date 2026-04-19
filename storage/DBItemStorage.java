package storage;

import model.Book;
import model.LibraryItem;
import model.Magazine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBItemStorage implements ItemStorage{
    public DBItemStorage() {
        DatabaseInitializer.initialize();
    }

    public void addItem(LibraryItem item) {
        String sql = "INSERT INTO items (type, title, author, year, issue_number) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (item instanceof Book) {
                Book b = (Book) item;
                pstmt.setString(1, "BOOK");
                pstmt.setString(2, b.getTitle());
                pstmt.setString(3, b.getAuthor());
                pstmt.setInt(4, b.getYear());
                pstmt.setNull(5, Types.INTEGER);
            } else if (item instanceof Magazine) {
                Magazine m = (Magazine) item;
                pstmt.setString(1, "MAGAZINE");
                pstmt.setString(2, m.getTitle());
                pstmt.setNull(3, Types.VARCHAR);
                pstmt.setNull(4, Types.INTEGER);
                pstmt.setInt(5, m.getIssueNumber());
            }
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error adding item: " + e.getMessage());
        }
    }

    public List<LibraryItem> getAllItems() {
        List<LibraryItem> items = new ArrayList<>();
        String sql = "SELECT * FROM items";
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String type = rs.getString("type");
                int id = rs.getInt("id");
                String title = rs.getString("title");

                if ("BOOK".equals(type)) {
                    String author = rs.getString("author");
                    int year = rs.getInt("year");
                    items.add(new Book(id, title, author, year));
                } else if ("MAGAZINE".equals(type)) {
                    int issue = rs.getInt("issue_number");
                    items.add(new Magazine(id, title, issue));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching items: " + e.getMessage());
        }
        return items;
    }

    public LibraryItem findById(int id) {
        String sql = "SELECT * FROM items WHERE id = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String type = rs.getString("type");
                    String title = rs.getString("title");
                    if ("BOOK".equals(type)) {
                        return new Book(id, title, rs.getString("author"), rs.getInt("year"));
                    } else if ("MAGAZINE".equals(type)) {
                        return new Magazine(id, title, rs.getInt("issue_number"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding item: " + e.getMessage());
        }
        return null;
    }

    public void updateItem(LibraryItem item) {String sql;
        if (item instanceof Book) {
            sql = "UPDATE items SET title = ?, author = ?, year = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                Book b = (Book) item;
                pstmt.setString(1, b.getTitle());
                pstmt.setString(2, b.getAuthor());
                pstmt.setInt(3, b.getYear());
                pstmt.setInt(4, b.getId());
                pstmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Error updating book: " + e.getMessage());
            }
        } else if (item instanceof Magazine) {
            sql = "UPDATE items SET title = ?, issue_number = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                Magazine m = (Magazine) item;
                pstmt.setString(1, m.getTitle());
                pstmt.setInt(2, m.getIssueNumber());
                pstmt.setInt(3, m.getId());
                pstmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Error updating magazine: " + e.getMessage());
            }
        }
    }

    public void deleteItem(int id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                throw new RuntimeException("Item with ID " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting item: " + e.getMessage());
        }
    }
}
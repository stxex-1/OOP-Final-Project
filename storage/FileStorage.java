package storage;

import model.Book;
import model.LibraryItem;
import model.Magazine;

import java.io.*;
import java.util.*;

public class FileStorage implements ItemStorage{
    private static final String fileName = "library.txt";
    private List<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public FileStorage() {
        loadFromFile();
        if (!items.isEmpty()) {
            nextId = items.stream().mapToInt(LibraryItem::getId).max().getAsInt() + 1;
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
                    LibraryItem item = parseLine(line);
                    items.add(item);
                } catch (Exception e) {
                    System.out.println("Skipping invalid line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (LibraryItem item : items) {
                writer.write(item.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving to file: " + e.getMessage());
        }
    }

    private LibraryItem parseLine(String line) {
        if (line.startsWith("BOOK|")) {
            return Book.fromFileLine(line);
        } else if (line.startsWith("MAGAZINE|")) {
            return Magazine.fromFileLine(line);
        } else {
            throw new IllegalArgumentException("Unknown type: " + line);
        }
    }

    public void addItem(LibraryItem item) {
        item.setId(nextId++);
        items.add(item);
        saveToFile();
    }

    public List<LibraryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    public void updateItem(LibraryItem updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == updatedItem.getId()) {
                items.set(i, updatedItem);
                saveToFile();
                return;
            }
        }
        throw new IllegalArgumentException("Item with ID " + updatedItem.getId() + " not found");
    }

    public void deleteItem(int id) {
        boolean removed = items.removeIf(item -> item.getId() == id);
        if (removed) {
            saveToFile();
        } else {
            throw new IllegalArgumentException("Item with ID " + id + " not found");
        }
    }
}
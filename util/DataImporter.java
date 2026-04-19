package util;

import model.Book;
import model.LibraryItem;
import model.Magazine;
import java.io.*;
import java.util.*;

public class DataImporter {
    public static List<LibraryItem> importFromCSV(File file) throws IOException {
        List<LibraryItem> items = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line == null) return items;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    String[] parts = line.split(",", -1);
                    String type = parts[0].trim();
                    int id = Integer.parseInt(parts[1].trim());
                    String title = parts[2].trim();

                    if (type.equalsIgnoreCase("BOOK")) {
                        String author = parts[3].trim();
                        int year = Integer.parseInt(parts[4].trim());
                        items.add(new Book(id, title, author, year));
                    } else if (type.equalsIgnoreCase("MAGAZINE")) {
                        int issue = Integer.parseInt(parts[5].trim());
                        items.add(new Magazine(id, title, issue));
                    }
                } catch (Exception e) {
                    System.err.println("Skipping invalid line: " + e.getMessage());
                }
            }
        }
        return items;
    }
}
package util;

import model.Book;
import model.LibraryItem;
import model.Magazine;
import java.io.*;
import java.util.List;

public class DataExporter {
    public static void exportToCSV(List<LibraryItem> items, File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Type,ID,Title,Author,Year,Issue");
            for (LibraryItem item : items) {
                if (item instanceof Book) {
                    Book b = (Book) item;
                    writer.printf("BOOK,%d,%s,%s,%d,%n",
                            b.getId(), b.getTitle(), b.getAuthor(), b.getYear());
                } else if (item instanceof Magazine) {
                    Magazine m = (Magazine) item;
                    writer.printf("MAGAZINE,%d,%s,,,%d%n",
                            m.getId(), m.getTitle(), m.getIssueNumber());
                }
            }
        }
    }
}

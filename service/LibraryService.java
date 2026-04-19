package service;

import model.Book;
import model.LibraryItem;
import model.Magazine;
import storage.ItemStorage;
import java.util.List;

public class LibraryService {
    private ItemStorage storage;

    public LibraryService(ItemStorage storage) {
        this.storage = storage;
    }

    public List<LibraryItem> getAllItems() {
        return storage.getAllItems();
    }

    public void addBook(String title, String author, int year) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("Year must be positive.");
        }
        Book book = new Book(0, title.trim(), author.trim(), year);
        storage.addItem(book);
        System.out.println("Book added.");
    }

    public void addMagazine(String title, int issueNumber) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be positive.");
        }
        Magazine magazine = new Magazine(0, title.trim(), issueNumber);
        storage.addItem(magazine);
        System.out.println("Magazine added.");
    }

    public void listAllItems() {
        var all = storage.getAllItems();
        if (all.isEmpty()) {
            System.out.println("Library is empty.");
        } else {
            for (LibraryItem item : all) {
                item.printInfo();
            }
        }
    }

    public void updateBook(int id, String newTitle, String newAuthor, int newYear) {
        LibraryItem item = storage.findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }
        if (!(item instanceof Book)) {
            throw new IllegalArgumentException("Item is not a book.");
        }
        Book book = (Book) item;
        if (newTitle != null && !newTitle.isBlank()) {
            book.setTitle(newTitle.trim());
        }
        if (newAuthor != null && !newAuthor.isBlank()) {
            book.setAuthor(newAuthor.trim());
        }
        if (newYear > 0) {
            book.setYear(newYear);
        }
        storage.updateItem(book);
        System.out.println("Book updated.");
    }

    public void updateMagazine(int id, String newTitle, int newIssue) {
        LibraryItem item = storage.findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }
        if (!(item instanceof Magazine)) {
            throw new IllegalArgumentException("Item is not a magazine.");
        }
        Magazine magazine = (Magazine) item;
        if (newTitle != null && !newTitle.isBlank()) {
            magazine.setTitle(newTitle.trim());
        }
        if (newIssue > 0) {
            magazine.setIssueNumber(newIssue);
        }
        storage.updateItem(magazine);
        System.out.println("Magazine updated.");
    }

    public void deleteItem(int id) {
        storage.deleteItem(id);
        System.out.println("Item deleted.");
    }
    public void addItem(LibraryItem item) {
        storage.addItem(item);
    }
}
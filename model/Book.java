package model;

public class Book extends LibraryItem {
    private String author;
    private int year;

    public Book(int id, String title, String author, int year) {
        super(id, title);
        this.author = author;
        this.year = year;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @Override
    public void printInfo() {
        System.out.printf("Book | ID: %d | %s by %s (%d)%n",
                id, title, author, year);
    }

    @Override
    public String toFileLine() {
        return String.format("BOOK|%d|%s|%s|%d", id, title, author, year);
    }

    public static Book fromFileLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5 || !parts[0].equals("BOOK")) {
            throw new IllegalArgumentException("Invalid book line: " + line);
        }
        int id = Integer.parseInt(parts[1]);
        String title = parts[2];
        String author = parts[3];
        int year = Integer.parseInt(parts[4]);
        return new Book(id, title, author, year);
    }
}
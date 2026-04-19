import model.Book;
import model.LibraryItem;
import model.Magazine;
import model.Role;
import model.User;
import service.AuthService;
import service.LibraryService;
import storage.FileStorage;
import storage.ItemStorage;
import storage.UserStorage;
import storage.UserStorageInterface;
import java.util.Scanner;

public class Main {
    private static UserStorageInterface userStorage = new UserStorage();
    private static AuthService authService = new AuthService(userStorage);

    private static ItemStorage itemStorage = new FileStorage();
    private static LibraryService libraryService = new LibraryService(itemStorage);
    private static Scanner scanner = new Scanner(System.in);

    private static void registerUser() {
        System.out.println("\nRegistration");
        System.out.print("Choose username: ");
        String username = scanner.nextLine();
        if (username.isBlank()) {
            System.out.println("Username cannot be empty.");
            return;
        }
        if (userStorage.findByUsername(username) != null) {
            System.out.println("Username already taken.");
            return;
        }

        System.out.print("Choose password: ");
        String password = scanner.nextLine();
        if (password.isBlank()) {
            System.out.println("Password cannot be empty.");
            return;
        }

        model.User newUser = new model.User(0, username, password, model.Role.USER);
        userStorage.addUser(newUser);
        System.out.println("Registration successful! You can now log in.");
    }

    public static void main(String[] args) {
        System.out.println("Hello! Welcome to Library Book Manager!");

        while (!authService.isLoggedIn()) {
            System.out.println("\nPlease choose an option:");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.print("> ");
            String option = scanner.nextLine();

            if (option.equals("1")) {
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password: ");
                String password = scanner.nextLine();

                if (authService.login(username, password)) {
                    System.out.println("Login successful! Hello, " + username + "!");
                } else {
                    System.out.println("Invalid username or password. Please try again.");
                }
            } else if (option.equals("2")) {
                registerUser();
            } else {
                System.out.println("Invalid option.");
            }
        }

        while (true) {
            System.out.println("\nWhat do you want to do? Write the number of the desired option, please!");
            System.out.println("1. Add book");
            System.out.println("2. Add magazine");
            System.out.println("3. List all items");
            System.out.println("4. Update item");
            System.out.println("5. Delete item");
            System.out.println("6. Logout");
            System.out.println("7. Exit");
            System.out.print("> ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> addBook();
                    case "2" -> addMagazine();
                    case "3" -> libraryService.listAllItems();
                    case "4" -> updateItem();
                    case "5" -> deleteItem();
                    case "6" -> {
                        authService.logout();
                        System.out.println("You have been logged out.");
                        main(args);
                        return;
                    }
                    case "7" -> {
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid option. Please, try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("Year: ");
        int year = Integer.parseInt(scanner.nextLine());
        libraryService.addBook(title, author, year);
    }

    private static void addMagazine() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Issue number: ");
        int issue = Integer.parseInt(scanner.nextLine());
        libraryService.addMagazine(title, issue);
    }

    private static void updateItem() {
        if (!authService.isAdmin()) {
            System.out.println("Access denied. Only administrator can update items.");
            return;
        }
        System.out.print("Enter ID of item to update: ");
        int id = Integer.parseInt(scanner.nextLine());
        LibraryItem item = itemStorage.findById(id);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }

        if (item instanceof Book) {
            Book book = (Book) item;
            System.out.println("Updating book");
            System.out.print("New title [" + book.getTitle() + "]: ");
            String newTitle = scanner.nextLine();
            System.out.print("New author [" + book.getAuthor() + "]: ");
            String newAuthor = scanner.nextLine();
            System.out.print("New year [" + book.getYear() + "]: ");
            String yearStr = scanner.nextLine();

            String finalTitle = newTitle.isBlank() ? null : newTitle;
            String finalAuthor = newAuthor.isBlank() ? null : newAuthor;
            int finalYear = yearStr.isBlank() ? -1 : Integer.parseInt(yearStr);
            libraryService.updateBook(id, finalTitle, finalAuthor, finalYear);
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            System.out.println("Updating magazine");
            System.out.print("New title [" + magazine.getTitle() + "]: ");
            String newTitle = scanner.nextLine();
            System.out.print("New issue number [" + magazine.getIssueNumber() + "]: ");
            String issueStr = scanner.nextLine();

            String finalTitle = newTitle.isBlank() ? null : newTitle;
            int finalIssue = issueStr.isBlank() ? -1 : Integer.parseInt(issueStr);
            libraryService.updateMagazine(id, finalTitle, finalIssue);
        }
    }

    private static void deleteItem() {
        if (!authService.isAdmin()) {
            System.out.println("Access denied. Only administrator can delete items.");
            return;
        }

        System.out.print("Enter ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());
        libraryService.deleteItem(id);
    }
}
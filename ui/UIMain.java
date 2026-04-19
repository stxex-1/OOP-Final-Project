package ui;

import service.AuthService;
import service.LibraryService;
import storage.*;

import javax.swing.*;

public class UIMain {
    public static void main(String[] args) {
        UserStorageInterface userStorage = new UserStorage();
        ItemStorage itemStorage = new FileStorage();

        AuthService authService = new AuthService(userStorage);
        LibraryService libraryService = new LibraryService(itemStorage);

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authService, userStorage, libraryService, itemStorage);
            loginFrame.setVisible(true);
        });
    }
}
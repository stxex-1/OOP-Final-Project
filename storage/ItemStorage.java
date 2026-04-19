package storage;

import model.LibraryItem;
import java.util.List;

public interface ItemStorage {
    void addItem(LibraryItem item);
    List<LibraryItem> getAllItems();
    LibraryItem findById(int id);
    void updateItem(LibraryItem item);
    void deleteItem(int id);
}
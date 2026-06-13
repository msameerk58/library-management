package library.service;

import library.exception.LibraryExceptions;
import library.model.Book;
import library.model.LibraryItem;
import library.model.Magazine;
import library.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages the library's catalog of Books and Magazines.
 * Demonstrates: Collections Framework (HashMap, ArrayList),
 * Generics, Iteration, Search algorithms.
 *
 * JVM Note: HashMap entries live on the Heap. The HashMap uses hashCode()
 * and equals() to locate entries in O(1) average time.
 */
public class CatalogService {

    // HashMap: itemId → LibraryItem for O(1) lookup by ID
    // Key insight: we store the parent type (LibraryItem) — polymorphism in action
    private final Map<String, LibraryItem> catalog;

    public CatalogService() {
        this.catalog = new HashMap<>();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // ADD methods
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Adds a new Book to the catalog.
     * @throws RuntimeException if itemId already exists (DuplicateEntryException).
     */
    public Book addBook(String title, String author, String isbn,
                        String genre, int publicationYear) {
        String id = IdGenerator.nextBookId();
        if (catalog.containsKey(id)) {
            throw LibraryExceptions.duplicateEntry("Book", id);
        }
        Book book = new Book(id, title, author, isbn, genre, publicationYear);
        catalog.put(id, book);
        return book;
    }

    /**
     * Adds a new Magazine to the catalog.
     */
    public Magazine addMagazine(String title, String publisher,
                                int issueNumber, String category, int publicationYear) {
        String id = IdGenerator.nextMagazineId();
        Magazine mag = new Magazine(id, title, publisher, issueNumber, category, publicationYear);
        catalog.put(id, mag);
        return mag;
    }

    /**
     * Loads items directly into the catalog (used during startup from file).
     * Polymorphism: LibraryItem reference accepts both Book and Magazine.
     */
    public void loadItem(LibraryItem item) {
        catalog.put(item.getItemId(), item);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // FIND / SEARCH methods
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Finds an item by its ID.
     * @throws RuntimeException (ItemNotFoundException) if not found.
     */
    public LibraryItem findById(String itemId) {
        LibraryItem item = catalog.get(itemId.toUpperCase());
        if (item == null) {
            throw LibraryExceptions.itemNotFound(itemId);
        }
        return item;
    }

    /**
     * Searches items by title (case-insensitive partial match).
     * Demonstrates: iteration over Collection values, String methods.
     */
    public List<LibraryItem> searchByTitle(String keyword) {
        String lower = keyword.toLowerCase();
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {         // iterating HashMap values
            if (item.getTitle().toLowerCase().contains(lower)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Searches books by author name (case-insensitive).
     */
    public List<Book> searchByAuthor(String author) {
        String lower = author.toLowerCase();
        List<Book> results = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {
            // instanceof check before downcast — safe type checking
            if (item instanceof Book) {
                Book book = (Book) item;
                if (book.getAuthor().toLowerCase().contains(lower)) {
                    results.add(book);
                }
            }
        }
        return results;
    }

    /**
     * Returns all items of a specific type ("BOOK" or "MAGAZINE").
     */
    public List<LibraryItem> getAllByType(String type) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {
            if (item.getItemType().equalsIgnoreCase(type)) {
                results.add(item);
            }
        }
        // Sort alphabetically by title using Comparator (lambda — Java 8+)
        results.sort(Comparator.comparing(LibraryItem::getTitle));
        return results;
    }

    /**
     * Returns all currently available items.
     */
    public List<LibraryItem> getAvailableItems() {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {
            if (item.isAvailable()) results.add(item);
        }
        return results;
    }

    /**
     * Returns all items in the catalog as a sorted list.
     */
    public List<LibraryItem> getAllItems() {
        List<LibraryItem> all = new ArrayList<>(catalog.values());
        all.sort(Comparator.comparing(LibraryItem::getItemId));
        return all;
    }

    /**
     * Returns all Book objects for file saving.
     */
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {
            if (item instanceof Book) books.add((Book) item);
        }
        return books;
    }

    /**
     * Returns all Magazine objects for file saving.
     */
    public List<Magazine> getAllMagazines() {
        List<Magazine> mags = new ArrayList<>();
        for (LibraryItem item : catalog.values()) {
            if (item instanceof Magazine) mags.add((Magazine) item);
        }
        return mags;
    }

    /**
     * Removes an item from the catalog.
     * @throws RuntimeException if item is currently checked out.
     */
    public void removeItem(String itemId) {
        LibraryItem item = findById(itemId);
        if (!item.isAvailable()) {
            throw LibraryExceptions.itemNotAvailable(itemId);
        }
        catalog.remove(itemId);
    }

    /** Returns the total number of items in the catalog. */
    public int getTotalCount()      { return catalog.size(); }

    /** Returns the count of available items. */
    public int getAvailableCount()  { return getAvailableItems().size(); }

    /** Returns the count of checked-out items. */
    public int getCheckedOutCount() { return getTotalCount() - getAvailableCount(); }
}

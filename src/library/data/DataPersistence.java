package library.data;

import library.exception.LibraryExceptions;
import library.model.Book;
import library.model.Magazine;
import library.model.Member;
import library.util.IdGenerator;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing of library data to/from CSV files.
 * Demonstrates: File Handling (FileReader, FileWriter, BufferedReader, PrintWriter),
 * Exception Handling (IOException), Collections, String manipulation.
 *
 * JVM Note: File I/O goes through the OS via JNI (Java Native Interface).
 * try-with-resources ensures the JVM closes streams via AutoCloseable,
 * even if an exception is thrown — preventing resource leaks.
 */
public class DataPersistence {

    // File names for data storage (relative to working directory)
    private static final String BOOKS_FILE    = "data/books.csv";
    private static final String MAGAZINES_FILE = "data/magazines.csv";
    private static final String MEMBERS_FILE   = "data/members.csv";

    // Header lines written at the top of each CSV for readability
    private static final String BOOKS_HEADER    = "TYPE,ID,TITLE,AUTHOR,ISBN,GENRE,YEAR,AVAILABLE,BORROWED_BY";
    private static final String MAGAZINES_HEADER = "TYPE,ID,TITLE,PUBLISHER,ISSUE,CATEGORY,YEAR,AVAILABLE,BORROWED_BY";
    private static final String MEMBERS_HEADER   = "ID,NAME,EMAIL,PHONE,BORROWED_ITEM_IDS";

    public DataPersistence() {
        ensureDataDirectory();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Initialization
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Creates the /data directory if it doesn't exist.
     * Demonstrates: File I/O with java.nio.file.Files.
     */
    private void ensureDataDirectory() {
        try {
            Files.createDirectories(Paths.get("data"));
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory. " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // SAVE Methods
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Saves all books to the books CSV file.
     * Demonstrates: try-with-resources (auto-closes PrintWriter), loops, file writing.
     */
    public void saveBooks(List<Book> books) {
        // try-with-resources: PrintWriter is automatically closed after the block
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            writer.println(BOOKS_HEADER);
            for (Book book : books) {           // for-each loop over Collections
                writer.println(book.toCsvString());
            }
        } catch (IOException e) {
            throw LibraryExceptions.persistenceError("save", BOOKS_FILE);
        }
    }

    /**
     * Saves all magazines to the magazines CSV file.
     */
    public void saveMagazines(List<Magazine> magazines) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MAGAZINES_FILE))) {
            writer.println(MAGAZINES_HEADER);
            for (Magazine mag : magazines) {
                writer.println(mag.toCsvString());
            }
        } catch (IOException e) {
            throw LibraryExceptions.persistenceError("save", MAGAZINES_FILE);
        }
    }

    /**
     * Saves all members to the members CSV file.
     */
    public void saveMembers(List<Member> members) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MEMBERS_FILE))) {
            writer.println(MEMBERS_HEADER);
            for (Member member : members) {
                writer.println(member.toCsvString());
            }
        } catch (IOException e) {
            throw LibraryExceptions.persistenceError("save", MEMBERS_FILE);
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // LOAD Methods
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Loads books from the CSV file.
     * Demonstrates: BufferedReader (efficient line-by-line reading),
     * String.split(), array indexing, parsing data types.
     */
    public List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOKS_FILE);
        if (!file.exists()) return books; // Return empty list if file not found

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {   // while loop for reading
                if (firstLine) { firstLine = false; continue; } // Skip header
                if (line.trim().isEmpty()) continue;

                // Split CSV line into array — demonstrates array usage
                String[] parts = line.split(",");

                if (parts.length >= 9) {
                    // Parse each field with appropriate data type conversion
                    String itemId    = parts[1].trim();
                    String title     = parts[2].trim();
                    String author    = parts[3].trim();
                    String isbn      = parts[4].trim();
                    String genre     = parts[5].trim();
                    int    year      = Integer.parseInt(parts[6].trim());
                    boolean available = Boolean.parseBoolean(parts[7].trim());
                    String borrowedBy = parts[8].trim().equals("NULL") ? null : parts[8].trim();

                    Book book = new Book(itemId, title, author, isbn, genre, year);

                    // Restore borrow state without going through normal checkout logic
                    if (!available && borrowedBy != null) {
                        book.checkOut(borrowedBy);
                    }

                    books.add(book);

                    // Seed the ID counter so generated IDs never clash with loaded ones
                    IdGenerator.seedCounters(
                        IdGenerator.extractNumber(itemId), 0, 0
                    );
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load books. Starting fresh.");
        } catch (NumberFormatException e) {
            System.err.println("Warning: Corrupt data in books file. Some records skipped.");
        }

        return books;
    }

    /**
     * Loads magazines from the CSV file.
     */
    public List<Magazine> loadMagazines() {
        List<Magazine> magazines = new ArrayList<>();
        File file = new File(MAGAZINES_FILE);
        if (!file.exists()) return magazines;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");

                if (parts.length >= 9) {
                    String  itemId    = parts[1].trim();
                    String  title     = parts[2].trim();
                    String  publisher = parts[3].trim();
                    int     issue     = Integer.parseInt(parts[4].trim());
                    String  category  = parts[5].trim();
                    int     year      = Integer.parseInt(parts[6].trim());
                    boolean available = Boolean.parseBoolean(parts[7].trim());
                    String  borrowedBy = parts[8].trim().equals("NULL") ? null : parts[8].trim();

                    Magazine mag = new Magazine(itemId, title, publisher, issue, category, year);
                    if (!available && borrowedBy != null) {
                        mag.checkOut(borrowedBy);
                    }

                    magazines.add(mag);
                    IdGenerator.seedCounters(0, IdGenerator.extractNumber(itemId), 0);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Warning: Could not load magazines. Starting fresh.");
        }

        return magazines;
    }

    /**
     * Loads members from the CSV file.
     */
    public List<Member> loadMembers() {
        List<Member> members = new ArrayList<>();
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) return members;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");

                if (parts.length >= 5) {
                    String memberId = parts[0].trim();
                    String name     = parts[1].trim();
                    String email    = parts[2].trim();
                    String phone    = parts[3].trim();

                    Member member = new Member(memberId, name, email, phone);

                    // Restore borrowed item IDs
                    String itemsField = parts[4].trim();
                    if (!itemsField.equals("NULL")) {
                        String[] itemIds = itemsField.split(";");
                        for (String itemId : itemIds) {     // for-each over array
                            if (!itemId.isEmpty()) {
                                member.addBorrowedItem(itemId.trim());
                            }
                        }
                    }

                    members.add(member);
                    IdGenerator.seedCounters(0, 0, IdGenerator.extractNumber(memberId));
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load members. Starting fresh.");
        }

        return members;
    }
}

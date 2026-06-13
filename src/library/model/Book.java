package library.model;

/**
 * Represents a Book in the library system.
 * Demonstrates: Inheritance (extends LibraryItem), Interface Implementation (Borrowable),
 * Encapsulation, Method Overriding (Polymorphism), Constructors.
 */
public class Book extends LibraryItem implements Borrowable {

    // Fields specific to a Book (not in the base class)
    private String author;
    private String isbn;
    private String genre;
    private String borrowedByMemberId; // null when available

    /**
     * Full constructor for a Book.
     * Calls super() to initialize base-class fields first (LibraryItem).
     * JVM: super() must be the FIRST statement in a subclass constructor.
     */
    public Book(String itemId, String title, String author,
                String isbn, String genre, int publicationYear) {
        super(itemId, title, publicationYear); // Initialize parent fields
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.borrowedByMemberId = null;
    }

    // ──────────────────────────────────────────────
    // Implementation of abstract methods from LibraryItem
    // Demonstrates: Polymorphism (runtime dispatch of overridden methods)
    // ──────────────────────────────────────────────

    @Override
    public String getItemType() {
        return "BOOK";
    }

    @Override
    public void displayDetails() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("  BOOK DETAILS");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf("  ID       : %s%n", getItemId());
        System.out.printf("  Title    : %s%n", getTitle());
        System.out.printf("  Author   : %s%n", author);
        System.out.printf("  ISBN     : %s%n", isbn);
        System.out.printf("  Genre    : %s%n", genre);
        System.out.printf("  Year     : %d%n", getPublicationYear());
        System.out.printf("  Status   : %s%n", getBorrowStatus());
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    // ──────────────────────────────────────────────
    // Implementation of Borrowable interface methods
    // ──────────────────────────────────────────────

    @Override
    public boolean checkOut(String memberId) {
        if (!isAvailable()) {
            return false; // Cannot check out an already borrowed book
        }
        setAvailable(false);
        this.borrowedByMemberId = memberId;
        return true;
    }

    @Override
    public boolean returnItem() {
        if (isAvailable()) {
            return false; // Book wasn't checked out
        }
        setAvailable(true);
        this.borrowedByMemberId = null;
        return true;
    }

    @Override
    public String getBorrowedByMemberId() {
        return borrowedByMemberId;
    }

    // ──────────────────────────────────────────────
    // Getters (Encapsulation)
    // ──────────────────────────────────────────────
    public String getAuthor() { return author; }
    public String getIsbn()   { return isbn; }
    public String getGenre()  { return genre; }

    /**
     * Returns a CSV-formatted string for file persistence.
     * Format: BOOK,itemId,title,author,isbn,genre,year,available,borrowedById
     */
    public String toCsvString() {
        return String.format("BOOK,%s,%s,%s,%s,%s,%d,%b,%s",
                getItemId(), getTitle(), author, isbn, genre, getPublicationYear(),
                isAvailable(), borrowedByMemberId == null ? "NULL" : borrowedByMemberId);
    }
}

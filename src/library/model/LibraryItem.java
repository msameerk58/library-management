package library.model;

/**
 * Abstract base class representing a generic library item.
 * Demonstrates: Abstraction, Encapsulation, Inheritance (base for Book/Magazine)
 *
 * JVM Note: This class is loaded by the ClassLoader when first referenced.
 * Being abstract means the JVM will never instantiate it directly.
 */
public abstract class LibraryItem {

    // Encapsulation: private fields with controlled access via getters/setters
    private String itemId;
    private String title;
    private int publicationYear;
    private boolean isAvailable;

    /**
     * Constructor chaining: subclasses call super() to initialize common fields.
     * JVM allocates memory on the Heap for every object created from subclasses.
     */
    public LibraryItem(String itemId, String title, int publicationYear) {
        this.itemId = itemId;
        this.title = title;
        this.publicationYear = publicationYear;
        this.isAvailable = true; // New items are always available by default
    }

    // ──────────────────────────────────────────────
    // Abstract method: forces every subclass to define its own display format.
    // Demonstrates: Abstraction + Polymorphism (runtime method dispatch)
    // ──────────────────────────────────────────────
    public abstract String getItemType();

    public abstract void displayDetails();

    // ──────────────────────────────────────────────
    // Getters & Setters — Encapsulation
    // ──────────────────────────────────────────────
    public String getItemId()                   { return itemId; }
    public String getTitle()                    { return title; }
    public int    getPublicationYear()          { return publicationYear; }
    public boolean isAvailable()               { return isAvailable; }

    public void setTitle(String title)          { this.title = title; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    /**
     * toString() override: used when printing the object directly.
     * Demonstrates: Polymorphism (method overriding from Object class).
     */
    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Title: %-35s | Year: %d | Status: %s",
                getItemType(), itemId, title, publicationYear,
                isAvailable ? "Available" : "Checked Out");
    }
}

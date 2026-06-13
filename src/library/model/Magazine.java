package library.model;

/**
 * Represents a Magazine in the library system.
 * Demonstrates: Inheritance, Interface Implementation, Polymorphism.
 * Same parent (LibraryItem), same interface (Borrowable) — different behaviour.
 */
public class Magazine extends LibraryItem implements Borrowable {

    private String publisher;
    private int    issueNumber;
    private String category;        // e.g., "Technology", "Science"
    private String borrowedByMemberId;

    public Magazine(String itemId, String title, String publisher,
                    int issueNumber, String category, int publicationYear) {
        super(itemId, title, publicationYear);
        this.publisher = publisher;
        this.issueNumber = issueNumber;
        this.category = category;
        this.borrowedByMemberId = null;
    }

    // ──────────────────────────────────────────────
    // Polymorphism: same method name, different behaviour from Book
    // ──────────────────────────────────────────────

    @Override
    public String getItemType() {
        return "MAGAZINE";
    }

    @Override
    public void displayDetails() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("  MAGAZINE DETAILS");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf("  ID       : %s%n", getItemId());
        System.out.printf("  Title    : %s%n", getTitle());
        System.out.printf("  Publisher: %s%n", publisher);
        System.out.printf("  Issue #  : %d%n", issueNumber);
        System.out.printf("  Category : %s%n", category);
        System.out.printf("  Year     : %d%n", getPublicationYear());
        System.out.printf("  Status   : %s%n", getBorrowStatus());
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    @Override
    public boolean checkOut(String memberId) {
        if (!isAvailable()) return false;
        setAvailable(false);
        this.borrowedByMemberId = memberId;
        return true;
    }

    @Override
    public boolean returnItem() {
        if (isAvailable()) return false;
        setAvailable(true);
        this.borrowedByMemberId = null;
        return true;
    }

    @Override
    public String getBorrowedByMemberId() {
        return borrowedByMemberId;
    }

    public String getPublisher()  { return publisher; }
    public int    getIssueNumber(){ return issueNumber; }
    public String getCategory()   { return category; }

    /**
     * CSV format: MAGAZINE,itemId,title,publisher,issueNumber,category,year,available,borrowedById
     */
    public String toCsvString() {
        return String.format("MAGAZINE,%s,%s,%s,%d,%s,%d,%b,%s",
                getItemId(), getTitle(), publisher, issueNumber, category,
                getPublicationYear(), isAvailable(),
                borrowedByMemberId == null ? "NULL" : borrowedByMemberId);
    }
}

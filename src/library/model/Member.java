package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a library member.
 * Demonstrates: Encapsulation, Collections (ArrayList), Constructor Overloading.
 */
public class Member {

    private static final int MAX_BORROW_LIMIT = 3; // Class-level constant

    private String memberId;
    private String name;
    private String email;
    private String phone;

    // Collections Framework: ArrayList to store currently borrowed item IDs
    private List<String> borrowedItemIds;

    /**
     * Primary constructor.
     */
    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowedItemIds = new ArrayList<>();
    }

    /**
     * Overloaded constructor (no phone number).
     * Demonstrates: Constructor Overloading.
     */
    public Member(String memberId, String name, String email) {
        this(memberId, name, email, "N/A"); // Delegates to primary constructor
    }

    // ──────────────────────────────────────────────
    // Business Methods
    // ──────────────────────────────────────────────

    /**
     * Returns true if this member can borrow more items.
     */
    public boolean canBorrow() {
        return borrowedItemIds.size() < MAX_BORROW_LIMIT;
    }

    /**
     * Adds an item ID to the member's borrowed list.
     * @return true if added, false if borrow limit reached.
     */
    public boolean addBorrowedItem(String itemId) {
        if (!canBorrow()) return false;
        borrowedItemIds.add(itemId);
        return true;
    }

    /**
     * Removes an item ID from the member's borrowed list upon return.
     * @return true if removed, false if item was not in the list.
     */
    public boolean removeBorrowedItem(String itemId) {
        return borrowedItemIds.remove(itemId);
    }

    public void displayDetails() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("  MEMBER DETAILS");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf("  Member ID    : %s%n", memberId);
        System.out.printf("  Name         : %s%n", name);
        System.out.printf("  Email        : %s%n", email);
        System.out.printf("  Phone        : %s%n", phone);
        System.out.printf("  Books Borrowed: %d / %d%n", borrowedItemIds.size(), MAX_BORROW_LIMIT);
        if (!borrowedItemIds.isEmpty()) {
            System.out.printf("  Item IDs     : %s%n", borrowedItemIds.toString());
        }
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    // ──────────────────────────────────────────────
    // Getters (Encapsulation)
    // ──────────────────────────────────────────────
    public String       getMemberId()       { return memberId; }
    public String       getName()           { return name; }
    public String       getEmail()          { return email; }
    public String       getPhone()          { return phone; }
    public int          getBorrowCount()    { return borrowedItemIds.size(); }
    public List<String> getBorrowedItemIds(){ return Collections.unmodifiableList(borrowedItemIds); }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public static int getMaxBorrowLimit() { return MAX_BORROW_LIMIT; }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-20s | Email: %-25s | Borrowed: %d/%d",
                memberId, name, email, borrowedItemIds.size(), MAX_BORROW_LIMIT);
    }

    /**
     * CSV format: memberId,name,email,phone,borrowedItemId1;borrowedItemId2
     */
    public String toCsvString() {
        String items = borrowedItemIds.isEmpty() ? "NULL" : String.join(";", borrowedItemIds);
        return String.format("%s,%s,%s,%s,%s", memberId, name, email, phone, items);
    }
}

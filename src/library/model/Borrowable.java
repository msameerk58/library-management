package library.model;

/**
 * Interface defining the contract for any item that can be borrowed.
 * Demonstrates: Interface, Abstraction, Loose Coupling
 *
 * JVM Note: Interfaces define method signatures stored in the Method Area.
 * Classes implementing this interface are checked at compile-time for compliance.
 */
public interface Borrowable {

    /**
     * Marks an item as checked out to a member.
     * @param memberId The ID of the member borrowing the item.
     * @return true if checkout succeeded, false otherwise.
     */
    boolean checkOut(String memberId);

    /**
     * Marks a checked-out item as returned.
     * @return true if return succeeded, false otherwise.
     */
    boolean returnItem();

    /**
     * Returns the ID of the member currently holding this item.
     * @return memberId string, or null if the item is available.
     */
    String getBorrowedByMemberId();

    /**
     * Default interface method (Java 8+): returns a status summary string.
     * Demonstrates: Default methods in interfaces.
     */
    default String getBorrowStatus() {
        String memberId = getBorrowedByMemberId();
        return (memberId == null) ? "Available" : "Borrowed by Member ID: " + memberId;
    }
}

package library.exception;

/**
 * Custom exception hierarchy for the Library Management System.
 * Demonstrates: Exception Handling, Custom Exceptions, Inheritance in exceptions.
 *
 * JVM Note: Exception objects are created on the Heap. When thrown, the JVM
 * unwinds the call stack searching for a matching catch block.
 */

// ══════════════════════════════════════════════════════════════════════════════
// Base custom exception — all library-specific exceptions extend this.
// Using RuntimeException (unchecked) for simplicity at this level.
// ══════════════════════════════════════════════════════════════════════════════
class LibraryException extends RuntimeException {

    private final String errorCode;

    public LibraryException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() {
        return String.format("[ERROR-%s] %s", errorCode, getMessage());
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown when a requested item is not found in the catalog.
// ══════════════════════════════════════════════════════════════════════════════
class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String itemId) {
        super("ITEM_NOT_FOUND",
              "Library item with ID '" + itemId + "' does not exist in the catalog.");
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown when a requested member is not found in the system.
// ══════════════════════════════════════════════════════════════════════════════
class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String memberId) {
        super("MEMBER_NOT_FOUND",
              "Member with ID '" + memberId + "' is not registered in the system.");
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown when an item is already borrowed and cannot be checked out again.
// ══════════════════════════════════════════════════════════════════════════════
class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String itemId) {
        super("ITEM_UNAVAILABLE",
              "Item '" + itemId + "' is currently checked out and not available.");
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown when a member has reached the maximum borrow limit.
// ══════════════════════════════════════════════════════════════════════════════
class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberId, int limit) {
        super("BORROW_LIMIT",
              "Member '" + memberId + "' has reached the maximum borrow limit of " + limit + " items.");
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown when a duplicate ID is used for a new item or member.
// ══════════════════════════════════════════════════════════════════════════════
class DuplicateEntryException extends LibraryException {
    public DuplicateEntryException(String type, String id) {
        super("DUPLICATE_ENTRY",
              type + " with ID '" + id + "' already exists in the system.");
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Thrown on file read/write errors during data persistence.
// ══════════════════════════════════════════════════════════════════════════════
class DataPersistenceException extends LibraryException {
    public DataPersistenceException(String operation, String filename) {
        super("FILE_ERROR",
              "Failed to " + operation + " data file: " + filename);
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// Public facade: export only what other packages need.
// Using a public wrapper class as the package entry point.
// ══════════════════════════════════════════════════════════════════════════════
/**
 * Public factory/access class for all library exceptions.
 * Other packages import this single class instead of multiple exception classes.
 */
public class LibraryExceptions {

    // Private constructor — this class is never instantiated
    private LibraryExceptions() {}

    // ── Static factory methods ────────────────────────────────────────────────

    public static LibraryException itemNotFound(String itemId) {
        return new ItemNotFoundException(itemId);
    }

    public static LibraryException memberNotFound(String memberId) {
        return new MemberNotFoundException(memberId);
    }

    public static LibraryException itemNotAvailable(String itemId) {
        return new ItemNotAvailableException(itemId);
    }

    public static LibraryException borrowLimitExceeded(String memberId, int limit) {
        return new BorrowLimitExceededException(memberId, limit);
    }

    public static LibraryException duplicateEntry(String type, String id) {
        return new DuplicateEntryException(type, id);
    }

    public static LibraryException persistenceError(String operation, String filename) {
        return new DataPersistenceException(operation, filename);
    }
}

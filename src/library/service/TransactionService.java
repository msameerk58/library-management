package library.service;

import library.exception.LibraryExceptions;
import library.model.Borrowable;
import library.model.LibraryItem;
import library.model.Member;

/**
 * Handles borrow and return transactions.
 * Demonstrates: Interface polymorphism (Borrowable), multiple service coordination,
 * Exception Handling, Method composition.
 *
 * Key OOP point: We use the Borrowable INTERFACE reference here — not Book or Magazine.
 * This means the code works for ANY item that implements Borrowable.
 */
public class TransactionService {

    private final CatalogService catalogService;
    private final MemberService  memberService;

    /**
     * Constructor Injection: dependencies passed in (loose coupling).
     */
    public TransactionService(CatalogService catalogService, MemberService memberService) {
        this.catalogService = catalogService;
        this.memberService  = memberService;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // BORROW Operation
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Processes a borrow request.
     * Validates member, validates item, checks availability and borrow limit.
     *
     * @param memberId ID of the member borrowing the item.
     * @param itemId   ID of the item to borrow.
     */
    public void borrowItem(String memberId, String itemId) {

        // Step 1: Validate member exists — throws MemberNotFoundException if not
        Member member = memberService.findById(memberId);

        // Step 2: Validate item exists — throws ItemNotFoundException if not
        LibraryItem item = catalogService.findById(itemId);

        // Step 3: Check if item is borrowable (implements Borrowable interface)
        if (!(item instanceof Borrowable)) {
            throw new RuntimeException("Item '" + itemId + "' cannot be borrowed.");
        }

        // Step 4: Check availability
        if (!item.isAvailable()) {
            throw LibraryExceptions.itemNotAvailable(itemId);
        }

        // Step 5: Check member's borrow limit
        if (!member.canBorrow()) {
            throw LibraryExceptions.borrowLimitExceeded(memberId, Member.getMaxBorrowLimit());
        }

        // Step 6: Perform checkout — using Borrowable interface reference (polymorphism)
        Borrowable borrowable = (Borrowable) item;
        borrowable.checkOut(memberId);

        // Step 7: Record the item in member's borrowed list
        member.addBorrowedItem(itemId);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // RETURN Operation
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Processes a return request.
     * Validates item exists and is actually checked out by this member.
     *
     * @param memberId ID of the member returning the item.
     * @param itemId   ID of the item being returned.
     */
    public void returnItem(String memberId, String itemId) {

        // Validate member
        Member member = memberService.findById(memberId);

        // Validate item
        LibraryItem item = catalogService.findById(itemId);

        // Check that the item is actually borrowed by this member
        if (!(item instanceof Borrowable)) {
            throw new RuntimeException("Item '" + itemId + "' is not a borrowable type.");
        }

        Borrowable borrowable = (Borrowable) item;
        String currentBorrower = borrowable.getBorrowedByMemberId();

        if (currentBorrower == null) {
            throw new RuntimeException("Item '" + itemId + "' is not currently checked out.");
        }

        if (!currentBorrower.equals(memberId)) {
            throw new RuntimeException("Item '" + itemId + "' was not borrowed by member '" + memberId + "'.");
        }

        // Process the return
        borrowable.returnItem();
        member.removeBorrowedItem(itemId);
    }
}

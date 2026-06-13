package library.service;

import library.data.DataPersistence;
import library.model.Book;
import library.model.LibraryItem;
import library.model.Magazine;
import library.model.Member;

import java.util.List;

/**
 * Facade class: single entry point for all library operations.
 * Wires together all services and manages save/load lifecycle.
 *
 * Demonstrates: Facade Design Pattern, Constructor chaining between services,
 * Single Responsibility, Composition over Inheritance.
 */
public class LibrarySystem {

    // Service layer objects — composition (LibrarySystem "has-a" each service)
    private final CatalogService     catalogService;
    private final MemberService      memberService;
    private final TransactionService transactionService;
    private final DataPersistence    dataPersistence;

    /**
     * Constructor: initialises all services and loads persisted data.
     * JVM loads and links classes on first use (lazy class loading).
     */
    public LibrarySystem() {
        this.catalogService     = new CatalogService();
        this.memberService      = new MemberService();
        this.transactionService = new TransactionService(catalogService, memberService);
        this.dataPersistence    = new DataPersistence();

        loadData(); // Restore state from files on startup
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Data Persistence
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Loads all saved data from files into the in-memory services.
     */
    private void loadData() {
        // Load Books
        for (Book book : dataPersistence.loadBooks()) {
            catalogService.loadItem(book);
        }
        // Load Magazines
        for (Magazine mag : dataPersistence.loadMagazines()) {
            catalogService.loadItem(mag);
        }
        // Load Members
        for (Member member : dataPersistence.loadMembers()) {
            memberService.loadMember(member);
        }
    }

    /**
     * Persists current in-memory state to CSV files.
     * Called on every modification and on system exit.
     */
    public void saveData() {
        dataPersistence.saveBooks(catalogService.getAllBooks());
        dataPersistence.saveMagazines(catalogService.getAllMagazines());
        dataPersistence.saveMembers(memberService.getAllMembers());
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Catalog Operations (delegate to CatalogService)
    // ──────────────────────────────────────────────────────────────────────────

    public Book addBook(String title, String author, String isbn,
                        String genre, int year) {
        Book b = catalogService.addBook(title, author, isbn, genre, year);
        saveData();
        return b;
    }

    public Magazine addMagazine(String title, String publisher,
                                int issue, String category, int year) {
        Magazine m = catalogService.addMagazine(title, publisher, issue, category, year);
        saveData();
        return m;
    }

    public LibraryItem findItemById(String itemId)              { return catalogService.findById(itemId); }
    public List<LibraryItem> searchByTitle(String keyword)      { return catalogService.searchByTitle(keyword); }
    public List<Book>        searchByAuthor(String author)      { return catalogService.searchByAuthor(author); }
    public List<LibraryItem> getAllItems()                       { return catalogService.getAllItems(); }
    public List<LibraryItem> getAllBooks()                       { return catalogService.getAllByType("BOOK"); }
    public List<LibraryItem> getAllMagazines()                   { return catalogService.getAllByType("MAGAZINE"); }
    public List<LibraryItem> getAvailableItems()                 { return catalogService.getAvailableItems(); }

    public void removeItem(String itemId) {
        catalogService.removeItem(itemId);
        saveData();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Member Operations (delegate to MemberService)
    // ──────────────────────────────────────────────────────────────────────────

    public Member registerMember(String name, String email, String phone) {
        Member m = memberService.registerMember(name, email, phone);
        saveData();
        return m;
    }

    public Member          findMemberById(String memberId)        { return memberService.findById(memberId); }
    public List<Member>    searchMemberByName(String name)        { return memberService.searchByName(name); }
    public List<Member>    getAllMembers()                         { return memberService.getAllMembers(); }
    public List<Member>    getActiveMembers()                      { return memberService.getActiveMembers(); }

    public void updateMember(String memberId, String name, String email, String phone) {
        memberService.updateMember(memberId, name, email, phone);
        saveData();
    }

    public void removeMember(String memberId) {
        memberService.removeMember(memberId);
        saveData();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Transaction Operations (delegate to TransactionService)
    // ──────────────────────────────────────────────────────────────────────────

    public void borrowItem(String memberId, String itemId) {
        transactionService.borrowItem(memberId, itemId);
        saveData();
    }

    public void returnItem(String memberId, String itemId) {
        transactionService.returnItem(memberId, itemId);
        saveData();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Statistics
    // ──────────────────────────────────────────────────────────────────────────

    public int getTotalItems()     { return catalogService.getTotalCount(); }
    public int getAvailableCount() { return catalogService.getAvailableCount(); }
    public int getCheckedOut()     { return catalogService.getCheckedOutCount(); }
    public int getTotalMembers()   { return memberService.getTotalMemberCount(); }
    public int getActiveMembers2() { return memberService.getActiveMemberCount(); }
}

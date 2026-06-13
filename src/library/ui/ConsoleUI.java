package library.ui;

import library.model.Book;
import library.model.LibraryItem;
import library.model.Magazine;
import library.model.Member;
import library.service.LibrarySystem;
import library.util.InputValidator;

import java.util.List;

/**
 * Console-based User Interface for the Library Management System.
 * Demonstrates: Loops (while, for-each), Switch statements, Method decomposition,
 * Exception Handling (try-catch for user-facing errors), String formatting.
 *
 * This class only handles UI concerns — it delegates all logic to LibrarySystem.
 * This is the Single Responsibility Principle in practice.
 */
public class ConsoleUI {

    private final LibrarySystem library;

    public ConsoleUI(LibrarySystem library) {
        this.library = library;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Entry Point
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Starts the main application loop.
     * Demonstrates: do-while loop, switch-case, graceful exit.
     */
    public void start() {
        printWelcome();

        int choice;
        do {
            printMainMenu();
            choice = InputValidator.readInt("  Enter choice: ", 0, 6);
            System.out.println();

            // Switch statement — control flow demonstration
            switch (choice) {
                case 1: menuCatalog();      break;
                case 2: menuMembers();      break;
                case 3: menuTransactions(); break;
                case 4: menuSearch();       break;
                case 5: menuReports();      break;
                case 6: loadSampleData();   break;
                case 0:
                    library.saveData();
                    System.out.println("\n  Data saved. Goodbye! 👋\n");
                    break;
                default:
                    InputValidator.printError("Invalid option.");
            }

        } while (choice != 0); // Loop until user chooses to exit
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Main Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void printWelcome() {
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║         LIBRARY MANAGEMENT SYSTEM  v1.0               ║");
        System.out.println("║            Java Console Application                   ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println("  Data will be auto-saved after each operation.\n");
    }

    private void printMainMenu() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│            MAIN MENU                │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Catalog Management              │");
        System.out.println("│  2. Member Management               │");
        System.out.println("│  3. Borrow / Return                 │");
        System.out.println("│  4. Search                          │");
        System.out.println("│  5. Reports & Statistics            │");
        System.out.println("│  6. Load Sample Data                │");
        System.out.println("│  0. Exit & Save                     │");
        System.out.println("└─────────────────────────────────────┘");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Catalog Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void menuCatalog() {
        InputValidator.printHeader("Catalog Management");
        System.out.println("  1. Add Book");
        System.out.println("  2. Add Magazine");
        System.out.println("  3. View All Books");
        System.out.println("  4. View All Magazines");
        System.out.println("  5. View Item Details");
        System.out.println("  6. Remove Item");
        System.out.println("  0. Back");

        int choice = InputValidator.readInt("  Enter choice: ", 0, 6);
        switch (choice) {
            case 1: addBook();         break;
            case 2: addMagazine();     break;
            case 3: viewAllBooks();    break;
            case 4: viewAllMagazines();break;
            case 5: viewItemDetails(); break;
            case 6: removeItem();      break;
        }
    }

    private void addBook() {
        InputValidator.printHeader("Add New Book");
        try {
            String title  = InputValidator.readNonEmptyString("  Title  : ");
            String author = InputValidator.readNonEmptyString("  Author : ");
            String isbn   = InputValidator.readNonEmptyString("  ISBN   : ");
            String genre  = InputValidator.readNonEmptyString("  Genre  : ");
            int    year   = InputValidator.readYear("  Year   : ");

            Book book = library.addBook(title, author, isbn, genre, year);
            InputValidator.printSuccess("Book added! Assigned ID: " + book.getItemId());

        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void addMagazine() {
        InputValidator.printHeader("Add New Magazine");
        try {
            String title     = InputValidator.readNonEmptyString("  Title     : ");
            String publisher = InputValidator.readNonEmptyString("  Publisher : ");
            int    issue     = InputValidator.readInt("  Issue #  : ", 1, 9999);
            String category  = InputValidator.readNonEmptyString("  Category  : ");
            int    year      = InputValidator.readYear("  Year     : ");

            Magazine mag = library.addMagazine(title, publisher, issue, category, year);
            InputValidator.printSuccess("Magazine added! Assigned ID: " + mag.getItemId());

        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewAllBooks() {
        InputValidator.printHeader("All Books");
        List<LibraryItem> books = library.getAllBooks();
        if (books.isEmpty()) {
            InputValidator.printInfo("No books in the catalog.");
        } else {
            System.out.printf("  %-8s %-35s %-20s %-6s %-12s%n",
                    "ID", "Title", "Author", "Year", "Status");
            InputValidator.printSeparator();
            for (LibraryItem item : books) {
                // Polymorphic call: toString() dispatches to Book.toString()
                Book b = (Book) item;
                System.out.printf("  %-8s %-35s %-20s %-6d %-12s%n",
                        b.getItemId(), truncate(b.getTitle(), 33),
                        truncate(b.getAuthor(), 18), b.getPublicationYear(),
                        b.isAvailable() ? "Available" : "Borrowed");
            }
            InputValidator.printInfo("Total: " + books.size() + " book(s).");
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewAllMagazines() {
        InputValidator.printHeader("All Magazines");
        List<LibraryItem> mags = library.getAllMagazines();
        if (mags.isEmpty()) {
            InputValidator.printInfo("No magazines in the catalog.");
        } else {
            System.out.printf("  %-8s %-30s %-20s %-6s %-12s%n",
                    "ID", "Title", "Publisher", "Issue", "Status");
            InputValidator.printSeparator();
            for (LibraryItem item : mags) {
                Magazine m = (Magazine) item;
                System.out.printf("  %-8s %-30s %-20s %-6d %-12s%n",
                        m.getItemId(), truncate(m.getTitle(), 28),
                        truncate(m.getPublisher(), 18), m.getIssueNumber(),
                        m.isAvailable() ? "Available" : "Borrowed");
            }
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewItemDetails() {
        String id = InputValidator.readNonEmptyString("  Enter Item ID: ").toUpperCase();
        try {
            library.findItemById(id).displayDetails(); // Polymorphic call!
        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void removeItem() {
        String id = InputValidator.readNonEmptyString("  Enter Item ID to remove: ").toUpperCase();
        try {
            LibraryItem item = library.findItemById(id);
            System.out.printf("  Remove: %s - %s?%n", item.getItemId(), item.getTitle());
            if (InputValidator.readConfirmation("  Confirm removal")) {
                library.removeItem(id);
                InputValidator.printSuccess("Item removed.");
            }
        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Members Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void menuMembers() {
        InputValidator.printHeader("Member Management");
        System.out.println("  1. Register New Member");
        System.out.println("  2. View All Members");
        System.out.println("  3. View Member Details");
        System.out.println("  4. Update Member");
        System.out.println("  5. Remove Member");
        System.out.println("  0. Back");

        int choice = InputValidator.readInt("  Enter choice: ", 0, 5);
        switch (choice) {
            case 1: registerMember();    break;
            case 2: viewAllMembers();    break;
            case 3: viewMemberDetails(); break;
            case 4: updateMember();      break;
            case 5: removeMember();      break;
        }
    }

    private void registerMember() {
        InputValidator.printHeader("Register New Member");
        try {
            String name  = InputValidator.readNonEmptyString("  Full Name : ");
            String email = InputValidator.readNonEmptyString("  Email     : ");
            String phone = InputValidator.readOptionalString("  Phone     ", "N/A");

            Member member = library.registerMember(name, email, phone);
            InputValidator.printSuccess("Member registered! ID: " + member.getMemberId());

        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewAllMembers() {
        InputValidator.printHeader("All Members");
        List<Member> members = library.getAllMembers();
        if (members.isEmpty()) {
            InputValidator.printInfo("No members registered.");
        } else {
            System.out.printf("  %-8s %-22s %-28s %-6s%n",
                    "ID", "Name", "Email", "Borrowed");
            InputValidator.printSeparator();
            for (Member m : members) {  // for-each loop — Collections iteration
                System.out.printf("  %-8s %-22s %-28s %d/%d%n",
                        m.getMemberId(), truncate(m.getName(), 20),
                        truncate(m.getEmail(), 26),
                        m.getBorrowCount(), Member.getMaxBorrowLimit());
            }
            InputValidator.printInfo("Total: " + members.size() + " member(s).");
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewMemberDetails() {
        String id = InputValidator.readNonEmptyString("  Enter Member ID: ").toUpperCase();
        try {
            library.findMemberById(id).displayDetails();
        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void updateMember() {
        String id = InputValidator.readNonEmptyString("  Enter Member ID to update: ").toUpperCase();
        try {
            Member existing = library.findMemberById(id);
            System.out.println("  Current: " + existing);
            String name  = InputValidator.readOptionalString("  New Name ", existing.getName());
            String email = InputValidator.readOptionalString("  New Email", existing.getEmail());
            String phone = InputValidator.readOptionalString("  New Phone", existing.getPhone());
            library.updateMember(id, name, email, phone);
            InputValidator.printSuccess("Member updated.");
        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void removeMember() {
        String id = InputValidator.readNonEmptyString("  Enter Member ID to remove: ").toUpperCase();
        try {
            Member m = library.findMemberById(id);
            System.out.printf("  Remove member: %s (%s)?%n", m.getName(), m.getMemberId());
            if (InputValidator.readConfirmation("  Confirm")) {
                library.removeMember(id);
                InputValidator.printSuccess("Member removed.");
            }
        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Transactions Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void menuTransactions() {
        InputValidator.printHeader("Borrow / Return");
        System.out.println("  1. Borrow Item");
        System.out.println("  2. Return Item");
        System.out.println("  0. Back");

        int choice = InputValidator.readInt("  Enter choice: ", 0, 2);
        switch (choice) {
            case 1: borrowItem(); break;
            case 2: returnItem(); break;
        }
    }

    private void borrowItem() {
        InputValidator.printHeader("Borrow Item");
        try {
            String memberId = InputValidator.readNonEmptyString("  Member ID : ").toUpperCase();
            String itemId   = InputValidator.readNonEmptyString("  Item ID   : ").toUpperCase();

            // Preview before confirming
            Member      member = library.findMemberById(memberId);
            LibraryItem item   = library.findItemById(itemId);

            System.out.printf("  Member : %s (%s)%n", member.getName(), member.getMemberId());
            System.out.printf("  Item   : %s (%s)%n", item.getTitle(), item.getItemId());
            System.out.printf("  Status : %s%n", item.isAvailable() ? "Available ✔" : "Not Available ✘");

            if (InputValidator.readConfirmation("  Confirm borrow")) {
                library.borrowItem(memberId, itemId);
                InputValidator.printSuccess("Item borrowed successfully!");
            }

        } catch (Exception e) {
            // Exception caught here — demonstrates exception propagation + handling
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    private void returnItem() {
        InputValidator.printHeader("Return Item");
        try {
            String memberId = InputValidator.readNonEmptyString("  Member ID : ").toUpperCase();
            String itemId   = InputValidator.readNonEmptyString("  Item ID   : ").toUpperCase();

            library.returnItem(memberId, itemId);
            InputValidator.printSuccess("Item returned successfully!");

        } catch (Exception e) {
            InputValidator.printError(e.getMessage());
        }
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Search Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void menuSearch() {
        InputValidator.printHeader("Search");
        System.out.println("  1. Search Items by Title");
        System.out.println("  2. Search Books by Author");
        System.out.println("  3. Search Members by Name");
        System.out.println("  4. View Available Items");
        System.out.println("  0. Back");

        int choice = InputValidator.readInt("  Enter choice: ", 0, 4);
        switch (choice) {
            case 1: searchByTitle();  break;
            case 2: searchByAuthor(); break;
            case 3: searchMember();   break;
            case 4: viewAvailable();  break;
        }
    }

    private void searchByTitle() {
        String keyword = InputValidator.readNonEmptyString("  Enter title keyword: ");
        List<LibraryItem> results = library.searchByTitle(keyword);
        printItemList("Search Results for: \"" + keyword + "\"", results);
        InputValidator.pressEnterToContinue();
    }

    private void searchByAuthor() {
        String author = InputValidator.readNonEmptyString("  Enter author name: ");
        List<Book> results = library.searchByAuthor(author);
        if (results.isEmpty()) {
            InputValidator.printInfo("No books found by author: " + author);
        } else {
            System.out.println("\n  Found " + results.size() + " result(s):");
            for (Book b : results) System.out.println("  " + b);
        }
        InputValidator.pressEnterToContinue();
    }

    private void searchMember() {
        String name = InputValidator.readNonEmptyString("  Enter member name: ");
        List<Member> results = library.searchMemberByName(name);
        if (results.isEmpty()) {
            InputValidator.printInfo("No members found with name: " + name);
        } else {
            System.out.println("\n  Found " + results.size() + " member(s):");
            for (Member m : results) System.out.println("  " + m);
        }
        InputValidator.pressEnterToContinue();
    }

    private void viewAvailable() {
        List<LibraryItem> available = library.getAvailableItems();
        printItemList("Available Items", available);
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Reports Menu
    // ──────────────────────────────────────────────────────────────────────────

    private void menuReports() {
        InputValidator.printHeader("Reports & Statistics");
        System.out.println();
        System.out.printf("  %-30s %d%n", "Total Items in Catalog:",    library.getTotalItems());
        System.out.printf("  %-30s %d%n", "Available Items:",           library.getAvailableCount());
        System.out.printf("  %-30s %d%n", "Currently Checked Out:",     library.getCheckedOut());
        System.out.println();
        System.out.printf("  %-30s %d%n", "Total Registered Members:",  library.getTotalMembers());
        System.out.printf("  %-30s %d%n", "Members with Active Loans:", library.getActiveMembers2());
        InputValidator.printSeparator();

        System.out.println("\n  Members with active loans:");
        List<Member> active = library.getActiveMembers();
        if (active.isEmpty()) {
            InputValidator.printInfo("No active loans.");
        } else {
            for (Member m : active) {
                System.out.printf("  %-8s %-20s → %d item(s): %s%n",
                        m.getMemberId(), m.getName(),
                        m.getBorrowCount(), m.getBorrowedItemIds());
            }
        }
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Sample Data Loader
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Loads sample data so the user can immediately test all features.
     * Demonstrates: multiple object creation, loops, exception handling.
     */
    private void loadSampleData() {
        InputValidator.printHeader("Loading Sample Data");

        // 2D String array for sample books — demonstrates arrays
        String[][] sampleBooks = {
            {"Clean Code",                "Robert C. Martin",  "9780132350884", "Programming", "2008"},
            {"The Pragmatic Programmer",  "Andrew Hunt",       "9780201616224", "Programming", "1999"},
            {"Design Patterns",           "Gang of Four",      "9780201633610", "Programming", "1994"},
            {"Effective Java",            "Joshua Bloch",      "9780134685991", "Programming", "2018"},
            {"Head First Java",           "Kathy Sierra",      "9780596009205", "Education",   "2005"},
            {"The Alchemist",             "Paulo Coelho",      "9780062315007", "Fiction",     "1988"},
        };

        int bookCount = 0;
        for (String[] book : sampleBooks) { // for-each loop over 2D array
            try {
                library.addBook(book[0], book[1], book[2], book[3],
                                Integer.parseInt(book[4]));
                bookCount++;
            } catch (Exception e) {
                // Skip duplicates silently during sample data load
            }
        }

        String[][] sampleMagazines = {
            {"National Geographic",  "NatGeo Society", "245", "Science",     "2024"},
            {"IEEE Spectrum",        "IEEE",           "61",  "Technology",  "2024"},
            {"Harvard Business Rev", "HBR Group",      "102", "Business",    "2024"},
        };

        int magCount = 0;
        for (String[] mag : sampleMagazines) {
            try {
                library.addMagazine(mag[0], mag[1], Integer.parseInt(mag[2]),
                                    mag[3], Integer.parseInt(mag[4]));
                magCount++;
            } catch (Exception e) { /* skip */ }
        }

        String[][] sampleMembers = {
            {"Alice Johnson",  "alice@example.com",  "9876543210"},
            {"Bob Smith",      "bob@example.com",    "9123456789"},
            {"Carol Williams", "carol@example.com",  "9988776655"},
        };

        int memCount = 0;
        for (String[] mem : sampleMembers) {
            try {
                library.registerMember(mem[0], mem[1], mem[2]);
                memCount++;
            } catch (Exception e) { /* skip duplicates */ }
        }

        InputValidator.printSuccess(String.format(
            "Sample data loaded: %d books, %d magazines, %d members.",
            bookCount, magCount, memCount));
        InputValidator.pressEnterToContinue();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────────────────────────────────

    private void printItemList(String title, List<LibraryItem> items) {
        InputValidator.printHeader(title);
        if (items.isEmpty()) {
            InputValidator.printInfo("No items found.");
            return;
        }
        System.out.printf("  %-8s %-8s %-35s %-12s%n", "ID", "Type", "Title", "Status");
        InputValidator.printSeparator();
        for (LibraryItem item : items) {
            System.out.printf("  %-8s %-8s %-35s %-12s%n",
                    item.getItemId(), item.getItemType(),
                    truncate(item.getTitle(), 33),
                    item.isAvailable() ? "Available" : "Borrowed");
        }
        InputValidator.printInfo("Total: " + items.size() + " result(s).");
    }

    /** Truncates a string to maxLen and appends "…" if needed. */
    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 1) + "…";
    }
}

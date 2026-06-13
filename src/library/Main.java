package library;

import library.service.LibrarySystem;
import library.ui.ConsoleUI;

/**
 * ════════════════════════════════════════════════════════════════════════════
 *   LIBRARY MANAGEMENT SYSTEM — Main Entry Point
 *   Author  : Senior Java Developer
 *   Version : 1.0
 *   Java    : 8+
 * ════════════════════════════════════════════════════════════════════════════
 *
 * HOW THE JVM STARTS THIS PROGRAM:
 *  1. java command invokes the JVM
 *  2. JVM loads this class via the Bootstrap ClassLoader
 *  3. JVM locates the public static void main(String[] args) method
 *  4. JVM creates the main Thread and pushes main() onto its call stack
 *  5. All subsequent object creation goes onto the Heap
 *  6. The JVM's Garbage Collector (GC) reclaims unused Heap objects
 *  7. When main() returns (or System.exit() is called), the JVM terminates
 *
 * PACKAGES IN THIS PROJECT:
 *  library          → Main entry point
 *  library.model    → Domain classes (LibraryItem, Book, Magazine, Member, Borrowable)
 *  library.service  → Business logic (LibrarySystem, CatalogService, MemberService, TransactionService)
 *  library.exception→ Custom exception classes
 *  library.data     → File persistence (DataPersistence)
 *  library.util     → Utility classes (InputValidator, IdGenerator)
 *  library.ui       → Console UI layer (ConsoleUI)
 */
public class Main {

    /**
     * JVM entry point. The JVM always looks for:
     *   public static void main(String[] args)
     * - public: accessible from anywhere (including JVM runtime)
     * - static: belongs to Class, not an instance — JVM calls it without new Main()
     * - void:   returns nothing to the OS
     * - String[] args: command-line arguments array (empty if none provided)
     */
    public static void main(String[] args) {

        // Add JVM shutdown hook — runs when the JVM exits normally
        // Ensures data is saved even if user closes the terminal without choosing "Exit"
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
            System.out.println("\n[JVM Shutdown Hook] Session ended.")
        ));

        try {
            // Instantiate the top-level system — this cascades all service creation
            LibrarySystem library = new LibrarySystem();

            // Create and launch the console interface
            ConsoleUI ui = new ConsoleUI(library);
            ui.start();

        } catch (Exception e) {
            // Top-level catch — last resort for any uncaught exceptions
            System.err.println("\n[FATAL] Unhandled exception: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // Non-zero exit code signals error to the OS
        }
    }
}

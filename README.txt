═══════════════════════════════════════════════════════════════════════════════
         LIBRARY MANAGEMENT SYSTEM — README
         Java Console Application | College Mini-Project
═══════════════════════════════════════════════════════════════════════════════

PROJECT TITLE
─────────────
  Library Management System (LMS)

PROJECT DESCRIPTION
───────────────────
  A fully functional console-based Library Management System that lets
  librarians manage books, magazines, and members, with borrow/return
  transactions and automatic file-based data persistence.

FOLDER STRUCTURE
────────────────
  LibraryManagementSystem/
  ├── src/
  │   └── library/
  │       ├── Main.java                        ← Entry point
  │       ├── model/
  │       │   ├── LibraryItem.java             ← Abstract base class
  │       │   ├── Borrowable.java              ← Interface
  │       │   ├── Book.java                    ← Concrete class (extends LibraryItem)
  │       │   ├── Magazine.java                ← Concrete class (extends LibraryItem)
  │       │   └── Member.java                  ← Member model
  │       ├── service/
  │       │   ├── LibrarySystem.java           ← Facade (main API)
  │       │   ├── CatalogService.java          ← Book/Magazine CRUD
  │       │   ├── MemberService.java           ← Member CRUD
  │       │   └── TransactionService.java      ← Borrow/Return logic
  │       ├── exception/
  │       │   └── LibraryExceptions.java       ← Custom exception hierarchy
  │       ├── data/
  │       │   └── DataPersistence.java         ← File read/write (CSV)
  │       ├── util/
  │       │   ├── InputValidator.java          ← Console I/O helpers
  │       │   └── IdGenerator.java             ← Auto ID generation
  │       └── ui/
  │           └── ConsoleUI.java               ← All menus & display
  ├── out/                                     ← Compiled .class files
  ├── data/                                    ← Auto-created on first run
  │   ├── books.csv
  │   ├── magazines.csv
  │   └── members.csv
  └── README.txt                               ← This file

HOW TO COMPILE & RUN
─────────────────────

  Step 1: Open a terminal and navigate to the project root:
    cd LibraryManagementSystem

  Step 2: Create the output directory:
    mkdir -p out

  Step 3: Compile all Java source files:
    javac -sourcepath src -d out $(find src -name "*.java")

    On Windows (Command Prompt):
    for /r src %f in (*.java) do javac -sourcepath src -d out "%f"

    On Windows (PowerShell):
    Get-ChildItem -Recurse -Filter "*.java" src | ForEach-Object { javac -sourcepath src -d out $_.FullName }

  Step 4: Run the program:
    java -cp out library.Main

REQUIREMENTS
─────────────
  • Java 8 or higher (JDK for compile, JRE for run)
  • No external libraries required (pure Core Java)

SAMPLE INPUT / OUTPUT
──────────────────────

  ╔════════════════════════════════════════════════════════╗
  ║         LIBRARY MANAGEMENT SYSTEM  v1.0               ║
  ║            Java Console Application                   ║
  ╚════════════════════════════════════════════════════════╝

  ┌─────────────────────────────────────┐
  │            MAIN MENU                │
  ├─────────────────────────────────────┤
  │  1. Catalog Management              │
  │  2. Member Management               │
  │  3. Borrow / Return                 │
  │  4. Search                          │
  │  5. Reports & Statistics            │
  │  6. Load Sample Data                │
  │  0. Exit & Save                     │
  └─────────────────────────────────────┘
  Enter choice: 6

  ══════════════════════════════════════════════════════
     LOADING SAMPLE DATA
  ══════════════════════════════════════════════════════

  ✔ SUCCESS: Sample data loaded: 6 books, 3 magazines, 3 members.

  Enter choice: 3  (Borrow/Return)
  Enter choice: 1  (Borrow)

  Member ID : M101
  Item ID   : B101

  Member : Alice Johnson (M101)
  Item   : Clean Code (B101)
  Status : Available ✔
  Confirm borrow (y/n): y

  ✔ SUCCESS: Item borrowed successfully!

FEATURES IMPLEMENTED
─────────────────────
  ✔ Add Books (with auto-generated ID)
  ✔ Add Magazines
  ✔ Register Members
  ✔ Borrow items (with limit enforcement: max 3 per member)
  ✔ Return items
  ✔ Search by title, author, member name
  ✔ View available items
  ✔ Reports & Statistics dashboard
  ✔ Auto-save to CSV files after every operation
  ✔ Data reload on startup (persistent state)
  ✔ Sample data loader for quick testing
  ✔ Input validation (non-empty, integer range, year)
  ✔ Full custom exception hierarchy

OOP CONCEPTS — WHERE USED
──────────────────────────

  ENCAPSULATION:
    Every field in LibraryItem, Book, Magazine, Member is private.
    Access is controlled through public getters/setters only.

  INHERITANCE:
    Book extends LibraryItem
    Magazine extends LibraryItem
    All custom exceptions extend LibraryException → RuntimeException

  POLYMORPHISM:
    LibraryItem reference holds both Book and Magazine objects.
    displayDetails() and getItemType() behave differently at runtime.
    Borrowable interface reference used in TransactionService —
    works for any item implementing Borrowable without knowing its type.

  ABSTRACTION:
    LibraryItem is abstract — cannot be instantiated directly.
    Abstract methods getItemType() and displayDetails() force subclasses
    to provide their own implementation.

  INTERFACES:
    Borrowable interface defines checkOut(), returnItem(), getBorrowedByMemberId().
    Default method getBorrowStatus() shows Java 8+ interface default methods.
    Both Book and Magazine implement it independently.

  CONSTRUCTORS:
    Constructor overloading in Member (with/without phone).
    Constructor chaining: Book/Magazine call super() to initialize LibraryItem.
    IdGenerator.nextBookId() is called before object creation.

JVM EXECUTION FLOW
──────────────────
  1. java library.Main → JVM starts, Bootstrap ClassLoader loads Main.class
  2. main() pushed onto Main Thread's call stack
  3. new LibrarySystem() → JVM allocates on Heap; triggers loading of all
     service classes (Application ClassLoader, lazy loading)
  4. loadData() reads CSV files via OS I/O (JNI call)
  5. ConsoleUI.start() loops on the call stack, allocating/deallocating
     temporary objects (Scanner input, result lists)
  6. Garbage Collector (G1GC in Java 21) periodically reclaims unreachable
     Heap objects (old search results, processed strings, etc.)
  7. Static fields (IdGenerator counters, InputValidator.scanner) live in
     the Method Area for the entire JVM lifetime
  8. On exit, JVM runs shutdown hooks, then terminates the process

INTERVIEW QUESTIONS FROM THIS PROJECT
──────────────────────────────────────

  Core Java:
  Q: Why is LibraryItem abstract instead of an interface?
  Q: What is the difference between extends and implements?
  Q: Why does Member use Collections.unmodifiableList()?
  Q: What happens if super() is not the first line in a constructor?
  Q: What is method overriding vs method overloading? Give examples.
  Q: Explain try-with-resources. Why is it better than finally?

  OOP:
  Q: Explain runtime polymorphism with an example from this project.
  Q: Why can't we instantiate LibraryItem directly?
  Q: What is the Liskov Substitution Principle? Does this code follow it?
  Q: What is the difference between IS-A and HAS-A relationships?

  Collections:
  Q: Why HashMap for catalog storage instead of ArrayList?
  Q: What is the time complexity of catalog.get(itemId)?
  Q: What does Collections.unmodifiableList() protect against?

  Exception Handling:
  Q: Why did you use RuntimeException instead of checked Exception?
  Q: What is exception chaining? Can you show an example?
  Q: What is the difference between throw and throws?

  File Handling:
  Q: Why use BufferedReader instead of FileReader directly?
  Q: What is try-with-resources and how does it relate to AutoCloseable?
  Q: What would happen if you don't close a FileWriter?

  JVM:
  Q: Where are static variables stored in the JVM memory model?
  Q: What is the difference between Heap and Stack in JVM?
  Q: What triggers garbage collection? Can you force it?
  Q: What is a ClassLoader? Which ClassLoader loads your classes?

═══════════════════════════════════════════════════════════════════════════════
  Total Source Lines: ~900 (across 15 Java files)
  Package Count     : 7 packages
  Class Count       : 15 classes + interfaces
═══════════════════════════════════════════════════════════════════════════════

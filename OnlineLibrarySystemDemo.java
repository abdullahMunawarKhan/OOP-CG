import java.util.*;
import java.util.concurrent.*;

// Custom Exceptions - Make sure ALL are defined
class BookNotFoundException extends Exception {
    public BookNotFoundException(String message) {
        super(message);
    }
}

class BookAlreadyIssuedException extends Exception {
    public BookAlreadyIssuedException(String message) {
        super(message);
    }
}

class MemberNotFoundException extends Exception {
    public MemberNotFoundException(String message) {
        super(message);
    }
}

class MaxBookLimitExceededException extends Exception {
    public MaxBookLimitExceededException(String message) {
        super(message);
    }
}

// This was the missing exception class causing the error
class InvalidOperationException extends Exception {
    public InvalidOperationException(String message) {
        super(message);
    }
}

// Base class - LibraryItem
abstract class LibraryItem {
    protected String itemId;
    protected String title;
    protected boolean isAvailable;
    
    public LibraryItem(String itemId, String title) {
        this.itemId = itemId;
        this.title = title;
        this.isAvailable = true;
    }
    
    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }
    
    // Abstract method to be implemented by subclasses
    public abstract void displayInfo();
    public abstract String getItemType();
}

// Subclass - Book
class OnlineBook extends LibraryItem {
    private String author;
    private String isbn;
    private String category;
    private String issuedTo;
    private Date issueDate;
    
    public OnlineBook(String itemId, String title, String author, String isbn, String category) {
        super(itemId, title);
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.issuedTo = null;
        this.issueDate = null;
    }
    
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getCategory() { return category; }
    public String getIssuedTo() { return issuedTo; }
    public Date getIssueDate() { return issueDate; }
    
    public void setIssuedTo(String issuedTo) { this.issuedTo = issuedTo; }
    public void setIssueDate(Date issueDate) { this.issueDate = issueDate; }
    
    @Override
    public void displayInfo() {
        System.out.printf("%-10s %-30s %-20s %-15s %-15s %-12s\n",
                itemId, title, author, isbn, category, 
                isAvailable ? "Available" : "Issued");
        if (!isAvailable && issuedTo != null) {
            System.out.println("         Issued to: " + issuedTo + " on " + issueDate);
        }
    }
    
    @Override
    public String getItemType() {
        return "Book";
    }
}

// Subclass - EBook (Demonstrates inheritance hierarchy)
class EBook extends OnlineBook {
    private double fileSize; // in MB
    private String format; // PDF, EPUB, etc.
    private String downloadUrl;
    
    public EBook(String itemId, String title, String author, String isbn, 
                 String category, double fileSize, String format, String downloadUrl) {
        super(itemId, title, author, isbn, category);
        this.fileSize = fileSize;
        this.format = format;
        this.downloadUrl = downloadUrl;
    }
    
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("         E-Book Details: %.2f MB, Format: %s\n", fileSize, format);
    }
    
    @Override
    public String getItemType() {
        return "E-Book";
    }
}

// Subclass - Magazine
class Magazine extends LibraryItem {
    private String publisher;
    private int issueNumber;
    private Date publishDate;
    
    public Magazine(String itemId, String title, String publisher, int issueNumber, Date publishDate) {
        super(itemId, title);
        this.publisher = publisher;
        this.issueNumber = issueNumber;
        this.publishDate = publishDate;
    }
    
    @Override
    public void displayInfo() {
        System.out.printf("%-10s %-30s %-20s Issue #%-5d %-12s\n",
                itemId, title, publisher, issueNumber, 
                isAvailable ? "Available" : "Issued");
    }
    
    @Override
    public String getItemType() {
        return "Magazine";
    }
}

// Base class - User
abstract class User {
    protected String userId;
    protected String name;
    protected String email;
    
    public User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }
    
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    
    public abstract void displayInfo();
}

// Subclass - LibraryMember
class LibraryMember extends User {
    private int booksIssued;
    private static final int MAX_BOOKS = 5;
    private List<String> issuedBooks;
    private String membershipType; // Regular, Premium
    
    public LibraryMember(String userId, String name, String email, String membershipType) {
        super(userId, name, email);
        this.membershipType = membershipType;
        this.booksIssued = 0;
        this.issuedBooks = new ArrayList<>();
    }
    
    public int getBooksIssued() { return booksIssued; }
    public String getMembershipType() { return membershipType; }
    public List<String> getIssuedBooks() { return issuedBooks; }
    
    public boolean canIssueBook() {
        int limit = membershipType.equals("Premium") ? MAX_BOOKS + 3 : MAX_BOOKS;
        return booksIssued < limit;
    }
    
    public void issueBook(String bookId) {
        booksIssued++;
        issuedBooks.add(bookId);
    }
    
    public void returnBook(String bookId) {
        if (booksIssued > 0) {
            booksIssued--;
            issuedBooks.remove(bookId);
        }
    }
    
    @Override
    public void displayInfo() {
        System.out.printf("%-10s %-25s %-30s %-10s %d books\n",
                userId, name, email, membershipType, booksIssued);
    }
}

// Thread class for processing book requests
class BookRequestProcessor implements Runnable {
    private String requestId;
    private String bookId;
    private String memberId;
    private OnlineLibrarySystem library;
    private String operation; // "issue" or "return"
    
    public BookRequestProcessor(String requestId, String bookId, String memberId, 
                               OnlineLibrarySystem library, String operation) {
        this.requestId = requestId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.library = library;
        this.operation = operation;
    }
    
    @Override
    public void run() {
        try {
            System.out.println("[" + Thread.currentThread().getName() + "] Processing request: " + requestId);
            Thread.sleep(1000); // Simulate network delay
            
            synchronized (library) {
                if (operation.equals("issue")) {
                    library.issueBook(bookId, memberId);
                } else if (operation.equals("return")) {
                    library.returnBook(bookId, memberId);
                }
            }
            
            System.out.println("[" + Thread.currentThread().getName() + "] Request " + requestId + " completed");
        } catch (Exception e) {
            System.err.println("[" + Thread.currentThread().getName() + "] Error: " + e.getMessage());
        }
    }
}

// Thread class for automated notifications
class NotificationService implements Runnable {
    private volatile boolean running = true;
    private OnlineLibrarySystem library;
    
    public NotificationService(OnlineLibrarySystem library) {
        this.library = library;
    }
    
    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(10000); // Check every 10 seconds
                System.out.println("\n[NOTIFICATION] System health check...");
                library.generateQuickStats();
            } catch (InterruptedException e) {
                System.out.println("[NOTIFICATION] Service stopped");
                break;
            }
        }
    }
    
    public void stop() {
        running = false;
    }
}

// Main Library System class
class OnlineLibrarySystem {
    private Map<String, LibraryItem> items;
    private Map<String, LibraryMember> members;
    private ExecutorService threadPool;
    private int requestCounter = 0;
    
    public OnlineLibrarySystem() {
        items = new ConcurrentHashMap<>();
        members = new ConcurrentHashMap<>();
        threadPool = Executors.newFixedThreadPool(5);
        initializeSystem();
    }
    
    private void initializeSystem() {
        // Add sample books
        items.put("B001", new OnlineBook("B001", "Effective Java", "Joshua Bloch", 
                "978-0134685991", "Programming"));
        items.put("B002", new OnlineBook("B002", "Clean Architecture", "Robert Martin", 
                "978-0134494166", "Software Design"));
        items.put("B003", new OnlineBook("B003", "Head First Design Patterns", "Eric Freeman", 
                "978-0596007126", "Design Patterns"));
        
        // Add e-books
        items.put("E001", new EBook("E001", "Java Concurrency in Practice", "Brian Goetz",
                "978-0321349606", "Programming", 5.2, "PDF", "http://library.com/ebooks/e001"));
        
        // Add magazines
        items.put("M001", new Magazine("M001", "Java Magazine", "Oracle", 45, new Date()));
        
        // Add sample members
        members.put("M001", new LibraryMember("M001", "Rahul Verma", "rahul@email.com", "Regular"));
        members.put("M002", new LibraryMember("M002", "Sneha Desai", "sneha@email.com", "Premium"));
        members.put("M003", new LibraryMember("M003", "Vikram Singh", "vikram@email.com", "Regular"));
    }
    
    // Thread-safe book issue operation - FIXED throws clause
    public synchronized void issueBook(String bookId, String memberId) 
            throws BookNotFoundException, MemberNotFoundException, 
                   BookAlreadyIssuedException, MaxBookLimitExceededException,
                   InvalidOperationException {
        
        LibraryItem item = items.get(bookId);
        if (item == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found!");
        }
        
        if (!(item instanceof OnlineBook)) {
            throw new InvalidOperationException("Only books can be issued!");
        }
        
        OnlineBook book = (OnlineBook) item;
        
        LibraryMember member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found!");
        }
        
        if (!book.isAvailable()) {
            throw new BookAlreadyIssuedException("Book '" + book.getTitle() + "' is already issued!");
        }
        
        if (!member.canIssueBook()) {
            throw new MaxBookLimitExceededException(
                "Member has reached maximum book limit! Books issued: " + member.getBooksIssued());
        }
        
        // Issue the book
        book.setAvailable(false);
        book.setIssuedTo(member.getName());
        book.setIssueDate(new Date());
        member.issueBook(bookId);
        
        System.out.println("✓ Book issued successfully!");
        System.out.println("  Book: " + book.getTitle());
        System.out.println("  Member: " + member.getName());
        System.out.println("  Date: " + new Date());
    }
    
    // Thread-safe book return operation - FIXED throws clause
    public synchronized void returnBook(String bookId, String memberId) 
            throws BookNotFoundException, MemberNotFoundException, InvalidOperationException {
        
        LibraryItem item = items.get(bookId);
        if (item == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found!");
        }
        
        if (!(item instanceof OnlineBook)) {
            throw new InvalidOperationException("Only books can be returned!");
        }
        
        OnlineBook book = (OnlineBook) item;
        
        LibraryMember member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found!");
        }
        
        if (book.isAvailable()) {
            throw new InvalidOperationException("Book is not issued!");
        }
        
        if (!member.getIssuedBooks().contains(bookId)) {
            throw new InvalidOperationException("This book was not issued to this member!");
        }
        
        // Return the book
        book.setAvailable(true);
        book.setIssuedTo(null);
        book.setIssueDate(null);
        member.returnBook(bookId);
        
        System.out.println("✓ Book returned successfully!");
        System.out.println("  Book: " + book.getTitle());
        System.out.println("  Member: " + member.getName());
    }
    
    // Submit book request as a thread
    public void submitBookRequest(String bookId, String memberId, String operation) {
        String requestId = "REQ" + (++requestCounter);
        BookRequestProcessor processor = new BookRequestProcessor(
            requestId, bookId, memberId, this, operation);
        threadPool.execute(processor);
        System.out.println("Request " + requestId + " submitted to thread pool");
    }
    
    // Display all items
    public void displayAllItems() {
        System.out.println("\n===== LIBRARY COLLECTION =====");
        System.out.printf("%-10s %-30s %-20s %-15s %-15s %-12s\n",
                "Item ID", "Title", "Author/Publisher", "ISBN/Issue", "Category/Type", "Status");
        System.out.println("=".repeat(110));
        
        for (LibraryItem item : items.values()) {
            item.displayInfo();
        }
    }
    
    // Display all members
    public void displayAllMembers() {
        System.out.println("\n===== LIBRARY MEMBERS =====");
        System.out.printf("%-10s %-25s %-30s %-10s %s\n",
                "Member ID", "Name", "Email", "Type", "Books");
        System.out.println("=".repeat(95));
        
        for (LibraryMember member : members.values()) {
            member.displayInfo();
        }
    }
    
    // Generate quick statistics
    public void generateQuickStats() {
        int totalBooks = 0, issuedBooks = 0, availableBooks = 0;
        
        for (LibraryItem item : items.values()) {
            if (item instanceof OnlineBook) {
                totalBooks++;
                if (item.isAvailable()) {
                    availableBooks++;
                } else {
                    issuedBooks++;
                }
            }
        }
        
        System.out.println("\n--- Quick Statistics ---");
        System.out.println("Total Books: " + totalBooks);
        System.out.println("Available: " + availableBooks);
        System.out.println("Issued: " + issuedBooks);
        System.out.println("Total Members: " + members.size());
    }
    
    // Shutdown thread pool
    public void shutdown() {
        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
        }
    }
    
    // Getters
    public LibraryItem getItem(String itemId) { return items.get(itemId); }
    public LibraryMember getMember(String memberId) { return members.get(memberId); }
    
    // Add methods
    public void addItem(LibraryItem item) { items.put(item.getItemId(), item); }
    public void addMember(LibraryMember member) { members.put(member.getUserId(), member); }
}

// Main class
public class OnlineLibrarySystemDemo {
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        OnlineLibrarySystem library = new OnlineLibrarySystem();
        
        // Start notification service in background
        NotificationService notificationService = new NotificationService(library);
        Thread notificationThread = new Thread(notificationService);
        notificationThread.setDaemon(true);
        notificationThread.start();
        
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║     ONLINE LIBRARY MANAGEMENT SYSTEM           ║");
        System.out.println("║  (with Inheritance, Exceptions & Threading)    ║");
        System.out.println("╚════════════════════════════════════════════════╝");
        
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Display All Items");
            System.out.println("2. Display All Members");
            System.out.println("3. Issue Book (Direct)");
            System.out.println("4. Return Book (Direct)");
            System.out.println("5. Issue Book (Threaded Request)");
            System.out.println("6. Return Book (Threaded Request)");
            System.out.println("7. Add New Member");
            System.out.println("8. Generate Statistics");
            System.out.println("9. Simulate Multiple Concurrent Requests");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = sc.nextInt();
                sc.nextLine();
                
                switch (choice) {
                    case 1:
                        library.displayAllItems();
                        break;
                        
                    case 2:
                        library.displayAllMembers();
                        break;
                        
                    case 3:
                        System.out.print("Enter Book ID: ");
                        String issueBookId = sc.nextLine();
                        System.out.print("Enter Member ID: ");
                        String issueMemberId = sc.nextLine();
                        
                        try {
                            library.issueBook(issueBookId, issueMemberId);
                        } catch (BookNotFoundException | MemberNotFoundException | 
                                BookAlreadyIssuedException | MaxBookLimitExceededException |
                                InvalidOperationException e) {
                            System.err.println("Error: " + e.getMessage());
                        }
                        break;
                        
                    case 4:
                        System.out.print("Enter Book ID: ");
                        String returnBookId = sc.nextLine();
                        System.out.print("Enter Member ID: ");
                        String returnMemberId = sc.nextLine();
                        
                        try {
                            library.returnBook(returnBookId, returnMemberId);
                        } catch (BookNotFoundException | MemberNotFoundException | 
                                InvalidOperationException e) {
                            System.err.println("Error: " + e.getMessage());
                        }
                        break;
                        
                    case 5:
                        System.out.print("Enter Book ID: ");
                        String threadIssueBookId = sc.nextLine();
                        System.out.print("Enter Member ID: ");
                        String threadIssueMemberId = sc.nextLine();
                        library.submitBookRequest(threadIssueBookId, threadIssueMemberId, "issue");
                        break;
                        
                    case 6:
                        System.out.print("Enter Book ID: ");
                        String threadReturnBookId = sc.nextLine();
                        System.out.print("Enter Member ID: ");
                        String threadReturnMemberId = sc.nextLine();
                        library.submitBookRequest(threadReturnBookId, threadReturnMemberId, "return");
                        break;
                        
                    case 7:
                        System.out.println("\n--- Add New Member ---");
                        System.out.print("Enter Member ID: ");
                        String memberId = sc.nextLine();
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Email: ");
                        String email = sc.nextLine();
                        System.out.print("Enter Membership Type (Regular/Premium): ");
                        String type = sc.nextLine();
                        
                        LibraryMember newMember = new LibraryMember(memberId, name, email, type);
                        library.addMember(newMember);
                        System.out.println("Member added successfully!");
                        break;
                        
                    case 8:
                        library.generateQuickStats();
                        break;
                        
                    case 9:
                        System.out.println("\n--- Simulating 5 Concurrent Book Requests ---");
                        library.submitBookRequest("B001", "M001", "issue");
                        library.submitBookRequest("B002", "M002", "issue");
                        library.submitBookRequest("B003", "M003", "issue");
                        library.submitBookRequest("E001", "M001", "issue");
                        library.submitBookRequest("B001", "M002", "issue"); // This should fail
                        System.out.println("All requests submitted. Check output for results.");
                        break;
                        
                    case 10:
                        System.out.println("\nShutting down system...");
                        library.shutdown();
                        notificationService.stop();
                        System.out.println("Thank you for using Online Library System!");
                        sc.close();
                        return;
                        
                    default:
                        System.out.println("Invalid choice!");
                }
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                sc.nextLine();
            }
        }
    }
}

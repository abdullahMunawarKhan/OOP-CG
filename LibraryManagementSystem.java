import java.util.Scanner;
import java.util.ArrayList;

// Book class representing individual books
class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private boolean isIssued;
    private String issuedTo;
    
    // Default constructor
    public Book() {
        this.bookId = "BOOK000";
        this.title = "Unknown";
        this.author = "Unknown";
        this.category = "General";
        this.isIssued = false;
        this.issuedTo = null;
    }
    
    // Parameterized constructor
    public Book(String bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isIssued = false;
        this.issuedTo = null;
    }
    
    // Getters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isIssued() { return isIssued; }
    public String getIssuedTo() { return issuedTo; }
    
    // Setters
    public void setIsIssued(boolean isIssued) { this.isIssued = isIssued; }
    public void setIssuedTo(String issuedTo) { this.issuedTo = issuedTo; }
    
    // Display book details
    public void displayBookInfo() {
        System.out.printf("%-12s %-30s %-20s %-15s %-10s\n",
                bookId, title, author, category, 
                isIssued ? "Issued" : "Available");
        if (isIssued && issuedTo != null) {
            System.out.println("    Issued to: " + issuedTo);
        }
    }
}

// Member class representing library members
class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private int booksIssued;
    private static final int MAX_BOOKS = 3;
    
    // Constructor
    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.booksIssued = 0;
    }
    
    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getBooksIssued() { return booksIssued; }
    
    // Check if member can issue more books
    public boolean canIssueBook() {
        return booksIssued < MAX_BOOKS;
    }
    
    // Issue a book to member
    public void issueBook() {
        if (canIssueBook()) {
            booksIssued++;
        }
    }
    
    // Return a book from member
    public void returnBook() {
        if (booksIssued > 0) {
            booksIssued--;
        }
    }
    
    // Display member details
    public void displayMemberInfo() {
        System.out.printf("%-12s %-25s %-30s %-15s %d/%d\n",
                memberId, name, email, phone, booksIssued, MAX_BOOKS);
    }
}

// Library class managing the entire system
class Library {
    private Book[] books;
    private ArrayList<Member> members;
    private int bookCount;
    private static final int MAX_BOOKS = 100;
    
    // Constructor
    public Library() {
        books = new Book[MAX_BOOKS];
        members = new ArrayList<>();
        bookCount = 0;
        initializeLibrary();
    }
    
    // Initialize with sample data
    private void initializeLibrary() {
        // Add sample books
        addBook(new Book("B001", "Java Programming", "James Gosling", "Programming"));
        addBook(new Book("B002", "Data Structures", "Mark Allen Weiss", "Computer Science"));
        addBook(new Book("B003", "Clean Code", "Robert C. Martin", "Programming"));
        addBook(new Book("B004", "Design Patterns", "Gang of Four", "Software Engineering"));
        addBook(new Book("B005", "The Pragmatic Programmer", "Hunt & Thomas", "Programming"));
        
        // Add sample members
        members.add(new Member("M001", "Rajesh Kumar", "rajesh@email.com", "9876543210"));
        members.add(new Member("M002", "Priya Sharma", "priya@email.com", "9876543211"));
        members.add(new Member("M003", "Amit Patel", "amit@email.com", "9876543212"));
    }
    
    // Add a new book
    public boolean addBook(Book book) {
        if (bookCount < MAX_BOOKS) {
            books[bookCount++] = book;
            return true;
        }
        return false;
    }
    
    // Search book by ID
    public Book searchBookById(String bookId) {
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getBookId().equalsIgnoreCase(bookId)) {
                return books[i];
            }
        }
        return null;
    }
    
    // Search books by title
    public void searchBooksByTitle(String title) {
        boolean found = false;
        System.out.println("\n--- Search Results ---");
        System.out.printf("%-12s %-30s %-20s %-15s %-10s\n",
                "Book ID", "Title", "Author", "Category", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getTitle().toLowerCase().contains(title.toLowerCase())) {
                books[i].displayBookInfo();
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("No books found with title containing: " + title);
        }
    }
    
    // Search books by author
    public void searchBooksByAuthor(String author) {
        boolean found = false;
        System.out.println("\n--- Search Results ---");
        System.out.printf("%-12s %-30s %-20s %-15s %-10s\n",
                "Book ID", "Title", "Author", "Category", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getAuthor().toLowerCase().contains(author.toLowerCase())) {
                books[i].displayBookInfo();
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("No books found by author: " + author);
        }
    }
    
    // Display all books
    public void displayAllBooks() {
        System.out.println("\n===== LIBRARY BOOK COLLECTION =====");
        System.out.printf("%-12s %-30s %-20s %-15s %-10s\n",
                "Book ID", "Title", "Author", "Category", "Status");
        System.out.println("================================================================================");
        
        for (int i = 0; i < bookCount; i++) {
            books[i].displayBookInfo();
        }
        System.out.println("\nTotal Books: " + bookCount);
    }
    
    // Display available books
    public void displayAvailableBooks() {
        System.out.println("\n===== AVAILABLE BOOKS =====");
        System.out.printf("%-12s %-30s %-20s %-15s\n",
                "Book ID", "Title", "Author", "Category");
        System.out.println("--------------------------------------------------------------------------------");
        
        int availableCount = 0;
        for (int i = 0; i < bookCount; i++) {
            if (!books[i].isIssued()) {
                books[i].displayBookInfo();
                availableCount++;
            }
        }
        System.out.println("\nAvailable Books: " + availableCount);
    }
    
    // Add a new member
    public void addMember(Member member) {
        members.add(member);
        System.out.println("Member added successfully!");
    }
    
    // Search member by ID
    public Member searchMemberById(String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberId)) {
                return member;
            }
        }
        return null;
    }
    
    // Display all members
    public void displayAllMembers() {
        System.out.println("\n===== LIBRARY MEMBERS =====");
        System.out.printf("%-12s %-25s %-30s %-15s %s\n",
                "Member ID", "Name", "Email", "Phone", "Books Issued");
        System.out.println("================================================================================");
        
        for (Member member : members) {
            member.displayMemberInfo();
        }
        System.out.println("\nTotal Members: " + members.size());
    }
    
    // Issue a book to a member
    public boolean issueBook(String bookId, String memberId) {
        Book book = searchBookById(bookId);
        Member member = searchMemberById(memberId);
        
        if (book == null) {
            System.out.println("Error: Book not found!");
            return false;
        }
        
        if (member == null) {
            System.out.println("Error: Member not found!");
            return false;
        }
        
        if (book.isIssued()) {
            System.out.println("Error: Book is already issued!");
            return false;
        }
        
        if (!member.canIssueBook()) {
            System.out.println("Error: Member has reached maximum book limit!");
            return false;
        }
        
        // Issue the book
        book.setIsIssued(true);
        book.setIssuedTo(member.getName());
        member.issueBook();
        
        System.out.println("\n✓ Book issued successfully!");
        System.out.println("Book: " + book.getTitle());
        System.out.println("Issued to: " + member.getName());
        System.out.println("Member can issue " + (3 - member.getBooksIssued()) + " more books");
        
        return true;
    }
    
    // Return a book
    public boolean returnBook(String bookId) {
        Book book = searchBookById(bookId);
        
        if (book == null) {
            System.out.println("Error: Book not found!");
            return false;
        }
        
        if (!book.isIssued()) {
            System.out.println("Error: Book is not issued!");
            return false;
        }
        
        String memberName = book.getIssuedTo();
        
        // Find member and update their record
        for (Member member : members) {
            if (member.getName().equals(memberName)) {
                member.returnBook();
                break;
            }
        }
        
        // Return the book
        book.setIsIssued(false);
        book.setIssuedTo(null);
        
        System.out.println("\n✓ Book returned successfully!");
        System.out.println("Book: " + book.getTitle());
        System.out.println("Returned by: " + memberName);
        
        return true;
    }
    
    // Generate library statistics
    public void generateStatistics() {
        int issuedBooks = 0;
        int availableBooks = 0;
        
        for (int i = 0; i < bookCount; i++) {
            if (books[i].isIssued()) {
                issuedBooks++;
            } else {
                availableBooks++;
            }
        }
        
        System.out.println("\n===== LIBRARY STATISTICS =====");
        System.out.println("Total Books: " + bookCount);
        System.out.println("Available Books: " + availableBooks);
        System.out.println("Issued Books: " + issuedBooks);
        System.out.println("Total Members: " + members.size());
        System.out.printf("Utilization Rate: %.2f%%\n", (issuedBooks * 100.0 / bookCount));
    }
}

// Main class
public class LibraryManagementSystem {
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Library library = new Library();
        
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║   INTERACTIVE LIBRARY MANAGEMENT SYSTEM        ║");
        System.out.println("╚════════════════════════════════════════════════╝");
        
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1.  Display All Books");
            System.out.println("2.  Display Available Books");
            System.out.println("3.  Search Book by ID");
            System.out.println("4.  Search Books by Title");
            System.out.println("5.  Search Books by Author");
            System.out.println("6.  Add New Book");
            System.out.println("7.  Display All Members");
            System.out.println("8.  Add New Member");
            System.out.println("9.  Issue Book");
            System.out.println("10. Return Book");
            System.out.println("11. Library Statistics");
            System.out.println("12. Exit");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = sc.nextInt();
                sc.nextLine(); // Consume newline
                
                switch (choice) {
                    case 1:
                        library.displayAllBooks();
                        break;
                        
                    case 2:
                        library.displayAvailableBooks();
                        break;
                        
                    case 3:
                        System.out.print("Enter Book ID: ");
                        String searchId = sc.nextLine();
                        Book book = library.searchBookById(searchId);
                        if (book != null) {
                            System.out.println("\n--- Book Found ---");
                            book.displayBookInfo();
                        } else {
                            System.out.println("Book not found!");
                        }
                        break;
                        
                    case 4:
                        System.out.print("Enter title to search: ");
                        String title = sc.nextLine();
                        library.searchBooksByTitle(title);
                        break;
                        
                    case 5:
                        System.out.print("Enter author name: ");
                        String author = sc.nextLine();
                        library.searchBooksByAuthor(author);
                        break;
                        
                    case 6:
                        System.out.println("\n--- Add New Book ---");
                        System.out.print("Enter Book ID: ");
                        String bookId = sc.nextLine();
                        System.out.print("Enter Title: ");
                        String bookTitle = sc.nextLine();
                        System.out.print("Enter Author: ");
                        String bookAuthor = sc.nextLine();
                        System.out.print("Enter Category: ");
                        String category = sc.nextLine();
                        
                        Book newBook = new Book(bookId, bookTitle, bookAuthor, category);
                        if (library.addBook(newBook)) {
                            System.out.println("Book added successfully!");
                        } else {
                            System.out.println("Error: Library is full!");
                        }
                        break;
                        
                    case 7:
                        library.displayAllMembers();
                        break;
                        
                    case 8:
                        System.out.println("\n--- Add New Member ---");
                        System.out.print("Enter Member ID: ");
                        String memberId = sc.nextLine();
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Email: ");
                        String email = sc.nextLine();
                        System.out.print("Enter Phone: ");
                        String phone = sc.nextLine();
                        
                        Member newMember = new Member(memberId, name, email, phone);
                        library.addMember(newMember);
                        break;
                        
                    case 9:
                        System.out.println("\n--- Issue Book ---");
                        System.out.print("Enter Book ID: ");
                        String issueBookId = sc.nextLine();
                        System.out.print("Enter Member ID: ");
                        String issueMemberId = sc.nextLine();
                        library.issueBook(issueBookId, issueMemberId);
                        break;
                        
                    case 10:
                        System.out.println("\n--- Return Book ---");
                        System.out.print("Enter Book ID: ");
                        String returnBookId = sc.nextLine();
                        library.returnBook(returnBookId);
                        break;
                        
                    case 11:
                        library.generateStatistics();
                        break;
                        
                    case 12:
                        System.out.println("\nThank you for using Library Management System!");
                        sc.close();
                        return;
                        
                    default:
                        System.out.println("Invalid choice! Please select 1-12.");
                }
                
            } catch (Exception e) {
                System.out.println("Error: Invalid input! " + e.getMessage());
                sc.nextLine(); // Clear buffer
            }
        }
    }
}

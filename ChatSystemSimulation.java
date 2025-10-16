import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

class ChatUser implements Runnable {
    private String userName;
    private volatile boolean running = true;
    private volatile boolean suspended = false;
    private int messageCount = 0;
    private int priority;
    private int maxMessages;
    
    public ChatUser(String userName, int priority) {
        this.userName = userName;
        this.priority = priority;
        this.maxMessages = 5;
    }
    
    public ChatUser(String userName, int priority, int maxMessages) {
        this.userName = userName;
        this.priority = priority;
        this.maxMessages = maxMessages;
    }
    
    @Override
    public void run() {
        System.out.println("[" + userName + "] joined the chat (Priority: " + priority + ")");
        
        while (running && messageCount < maxMessages) {
            synchronized (this) {
                while (suspended) {
                    try {
                        System.out.println("[" + userName + "] is suspended, waiting...");
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("[" + userName + "] was interrupted during suspension");
                        return;
                    }
                }
            }
            
            if (!running) break; // Check again after resumption
            
            try {
                messageCount++;
                sendMessage("Hello, this is message " + messageCount);
                
                // Random delay between messages
                int delay = 1000 + (int)(Math.random() * 2000);
                Thread.sleep(delay);
                
            } catch (InterruptedException e) {
                System.out.println("[" + userName + "] interrupted while sending message");
                break;
            }
        }
        
        System.out.println("[" + userName + "] has left the chat (Sent " + messageCount + " messages)");
    }
    
    public void sendMessage(String message) {
        long timestamp = System.currentTimeMillis();
        System.out.println("[" + userName + "] [Priority-" + priority + "] [" + timestamp % 10000 + "]: " + message);
    }
    
    public synchronized void suspend() {
        if (!suspended) {
            suspended = true;
            System.out.println("[SYSTEM] " + userName + " has been suspended");
        }
    }
    
    public synchronized void resume() {
        if (suspended) {
            suspended = false;
            notify();
            System.out.println("[SYSTEM] " + userName + " has been resumed");
        }
    }
    
    public void stop() {
        running = false;
        // Interrupt if suspended
        synchronized (this) {
            if (suspended) {
                notify();
            }
        }
        System.out.println("[SYSTEM] " + userName + " has been stopped");
    }
    
    // Getters
    public String getUserName() { return userName; }
    public int getPriority() { return priority; }
    public boolean isRunning() { return running; }
    public boolean isSuspended() { return suspended; }
    public int getMessageCount() { return messageCount; }
}

// CHANGED CLASS NAME TO MATCH WHAT YOU'RE TRYING TO RUN
public class ChatSystemSimulation {
    private static List<ChatUser> users = new ArrayList<>();
    private static List<Thread> threads = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║        INTERACTIVE MULTI-THREADED CHAT         ║");
        System.out.println("║              SYSTEM SIMULATION                 ║");
        System.out.println("╚════════════════════════════════════════════════╝");
        
        // Initialize with default users
        initializeDefaultUsers();
        
        while (true) {
            displayMenu();
            int choice = getChoice();
            
            switch (choice) {
                case 1:
                    startAllThreads();
                    break;
                case 2:
                    displayThreadStatus();
                    break;
                case 3:
                    suspendUser();
                    break;
                case 4:
                    resumeUser();
                    break;
                case 5:
                    stopUser();
                    break;
                case 6:
                    addNewUser();
                    break;
                case 7:
                    demonstrateThreadOperations();
                    break;
                case 8:
                    waitForAllThreads();
                    break;
                case 9:
                    System.out.println("\nShutting down chat system...");
                    stopAllUsers();
                    System.out.println("Thank you for using the chat system!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
    
    private static void initializeDefaultUsers() {
        users.add(new ChatUser("Alice", Thread.MAX_PRIORITY));
        users.add(new ChatUser("Bob", Thread.NORM_PRIORITY));
        users.add(new ChatUser("Charlie", Thread.MIN_PRIORITY));
        users.add(new ChatUser("Admin", Thread.MAX_PRIORITY, 3));
        
        System.out.println("\nInitialized with 4 default users: Alice, Bob, Charlie, Admin");
    }
    
    private static void displayMenu() {
        System.out.println("\n========== CHAT SYSTEM MENU ==========");
        System.out.println("1. Start All Chat Threads");
        System.out.println("2. Display Thread Status");
        System.out.println("3. Suspend User");
        System.out.println("4. Resume User");
        System.out.println("5. Stop User");
        System.out.println("6. Add New User");
        System.out.println("7. Demonstrate Thread Operations");
        System.out.println("8. Wait for All Threads to Complete");
        System.out.println("9. Exit");
        System.out.print("Enter your choice (1-9): ");
    }
    
    private static int getChoice() {
        try {
            return scanner.nextInt();
        } catch (Exception e) {
            scanner.nextLine(); // Clear invalid input
            return -1;
        }
    }
    
    private static void startAllThreads() {
        if (!threads.isEmpty()) {
            System.out.println("Threads are already running! Stop them first or restart the program.");
            return;
        }
        
        System.out.println("\n[SYSTEM] Starting all chat threads...");
        
        for (ChatUser user : users) {
            Thread thread = new Thread(user);
            thread.setPriority(user.getPriority());
            threads.add(thread);
            thread.start();
            
            // Small delay between starting threads
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("[SYSTEM] All threads started successfully!");
    }
    
    private static void displayThreadStatus() {
        System.out.println("\n===== THREAD STATUS =====");
        
        if (threads.isEmpty()) {
            System.out.println("No threads are currently running.");
            return;
        }
        
        for (int i = 0; i < users.size() && i < threads.size(); i++) {
            ChatUser user = users.get(i);
            Thread thread = threads.get(i);
            
            System.out.printf("%-12s | Priority: %-2d | Alive: %-5s | Suspended: %-5s | Messages: %d\n",
                    user.getUserName(),
                    user.getPriority(),
                    thread.isAlive(),
                    user.isSuspended(),
                    user.getMessageCount());
        }
    }
    
    private static void suspendUser() {
        System.out.print("\nEnter username to suspend: ");
        scanner.nextLine(); // Clear buffer
        String username = scanner.nextLine();
        
        ChatUser user = findUserByName(username);
        if (user != null) {
            user.suspend();
        } else {
            System.out.println("User '" + username + "' not found!");
        }
    }
    
    private static void resumeUser() {
        System.out.print("\nEnter username to resume: ");
        scanner.nextLine(); // Clear buffer
        String username = scanner.nextLine();
        
        ChatUser user = findUserByName(username);
        if (user != null) {
            user.resume();
        } else {
            System.out.println("User '" + username + "' not found!");
        }
    }
    
    private static void stopUser() {
        System.out.print("\nEnter username to stop: ");
        scanner.nextLine(); // Clear buffer
        String username = scanner.nextLine();
        
        ChatUser user = findUserByName(username);
        if (user != null) {
            user.stop();
        } else {
            System.out.println("User '" + username + "' not found!");
        }
    }
    
    private static void addNewUser() {
        scanner.nextLine(); // Clear buffer
        System.out.print("\nEnter username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter priority (1-10): ");
        int priority = scanner.nextInt();
        priority = Math.max(1, Math.min(10, priority)); // Clamp between 1-10
        
        System.out.print("Enter max messages (default 5): ");
        int maxMessages = scanner.nextInt();
        
        ChatUser newUser = new ChatUser(username, priority, maxMessages);
        users.add(newUser);
        
        System.out.println("User '" + username + "' added successfully!");
        
        // If threads are running, start this user too
        if (!threads.isEmpty()) {
            Thread thread = new Thread(newUser);
            thread.setPriority(priority);
            threads.add(thread);
            thread.start();
            System.out.println("Started thread for " + username);
        }
    }
    
    private static void demonstrateThreadOperations() {
        if (threads.isEmpty()) {
            System.out.println("No threads running. Start threads first!");
            return;
        }
        
        System.out.println("\n===== DEMONSTRATING THREAD OPERATIONS =====");
        
        try {
            // Wait a bit for threads to start messaging
            Thread.sleep(2000);
            
            // Suspend Bob
            ChatUser bob = findUserByName("Bob");
            if (bob != null) {
                System.out.println("\n--- Suspending Bob ---");
                bob.suspend();
                Thread.sleep(3000);
                
                System.out.println("\n--- Resuming Bob ---");
                bob.resume();
                Thread.sleep(2000);
            }
            
            // Stop Charlie
            ChatUser charlie = findUserByName("Charlie");
            if (charlie != null) {
                System.out.println("\n--- Stopping Charlie ---");
                charlie.stop();
            }
            
            System.out.println("\nDemonstration complete!");
            
        } catch (InterruptedException e) {
            System.out.println("Demonstration interrupted: " + e.getMessage());
        }
    }
    
    private static void waitForAllThreads() {
        if (threads.isEmpty()) {
            System.out.println("No threads to wait for.");
            return;
        }
        
        System.out.println("\nWaiting for all threads to complete...");
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for thread: " + e.getMessage());
            }
        }
        
        threads.clear();
        System.out.println("All threads have completed!");
    }
    
    private static void stopAllUsers() {
        for (ChatUser user : users) {
            user.stop();
        }
        
        // Wait for all threads to finish
        waitForAllThreads();
    }
    
    private static ChatUser findUserByName(String username) {
        for (ChatUser user : users) {
            if (user.getUserName().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }
}

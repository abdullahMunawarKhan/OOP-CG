import java.util.ArrayList;
import java.util.Scanner;

class Product {
    private String productId;
    private String name;
    private int quantity;
    private double price;
    private double discount;
    
    // Default constructor
    public Product() {
        this.productId = "P000";
        this.name = "Unknown";
        this.quantity = 0;
        this.price = 0.0;
        this.discount = 0.0;
    }
    
    // Parameterized constructor
    public Product(String productId, String name, int quantity, double price) {
        this.productId = productId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.discount = calculateDiscount(quantity, price);
    }
    
    // Overloaded constructor
    public Product(String name, double price) {
        this.productId = "P" + (int)(Math.random() * 1000);
        this.name = name;
        this.quantity = 1;
        this.price = price;
        this.discount = 0.0;
    }
    
    // Overloaded constructor with quantity
    public Product(String productId, String name, int quantity, double price, double discount) {
        this.productId = productId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.discount = discount;
    }
    
    // Calculate discount based on business logic
    private double calculateDiscount(int quantity, double price) {
        double totalCost = quantity * price;
        if (totalCost > 5000) {
            return 15.0; // 15% discount
        } else if (totalCost > 2000) {
            return 10.0; // 10% discount
        } else if (quantity > 5) {
            return 5.0; // 5% discount
        }
        return 0.0;
    }
    
    // Calculate total cost after discount
    public double calculateTotal() {
        double subtotal = quantity * price;
        double discountAmount = subtotal * (discount / 100);
        return subtotal - discountAmount;
    }
    
    // Display product line in invoice
    public void displayInvoiceLine() {
        double subtotal = quantity * price;
        double discountAmount = subtotal * (discount / 100);
        double total = calculateTotal();
        
        System.out.printf("%-10s %-20s %5d %10.2f %15.2f %10.2f%% %15.2f\n",
                productId, name, quantity, price, subtotal, discount, total);
    }
    
    // Getters and Setters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getDiscount() { return discount; }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.discount = calculateDiscount(quantity, price);
    }
}

public class ECommerceSystem {
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Product> cart = new ArrayList<>();
        
        System.out.println("===== E-COMMERCE ORDER PROCESSING SYSTEM =====\n");
        
        // Pre-initialized products using different constructors
        System.out.println("--- Pre-loaded Products ---");
        Product p1 = new Product("P001", "Laptop", 1, 45000.00);
        Product p2 = new Product("Wireless Mouse", 899.00);
        Product p3 = new Product("P003", "USB Cable", 10, 150.00, 5.0);
        
        cart.add(p1);
        cart.add(p2);
        cart.add(p3);
        
        System.out.println("3 products added to cart automatically.\n");
        
        // User input for additional products
        System.out.print("How many additional products do you want to add? ");
        try {
            int numProducts = sc.nextInt();
            sc.nextLine(); // Consume newline
            
            for (int i = 0; i < numProducts; i++) {
                System.out.println("\n--- Enter details for Product " + (i + 1) + " ---");
                
                System.out.print("Product ID: ");
                String id = sc.nextLine();
                
                System.out.print("Product Name: ");
                String name = sc.nextLine();
                
                System.out.print("Quantity: ");
                int quantity = sc.nextInt();
                
                if (quantity < 0) {
                    throw new IllegalArgumentException("Quantity cannot be negative!");
                }
                
                System.out.print("Price per unit: ");
                double price = sc.nextDouble();
                sc.nextLine(); // Consume newline
                
                if (price < 0) {
                    throw new IllegalArgumentException("Price cannot be negative!");
                }
                
                Product product = new Product(id, name, quantity, price);
                cart.add(product);
                
                System.out.println("Product added successfully!");
            }
            
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: Invalid input! " + e.getMessage());
            sc.nextLine();
        }
        
        // Display Invoice
        displayInvoice(cart);
        
        sc.close();
    }
    
    public static void displayInvoice(ArrayList<Product> cart) {
        System.out.println("\n\n");
        System.out.println("====================================================================");
        System.out.println("                        INVOICE SUMMARY                             ");
        System.out.println("====================================================================");
        System.out.printf("%-10s %-20s %5s %10s %15s %10s %15s\n",
                "Product ID", "Name", "Qty", "Price", "Subtotal", "Discount", "Total");
        System.out.println("--------------------------------------------------------------------");
        
        double grandTotal = 0.0;
        
        for (Product product : cart) {
            product.displayInvoiceLine();
            grandTotal += product.calculateTotal();
        }
        
        System.out.println("====================================================================");
        System.out.printf("%70s %.2f\n", "GRAND TOTAL: Rs. ", grandTotal);
        System.out.println("====================================================================");
        System.out.println("\nThank you for shopping with us!");
    }
}

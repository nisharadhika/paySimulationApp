import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicLong;


record Product(long id, String name, double price) {
    @Override
    public String toString() {
        return String.format("[%d] %s (Price: $%.2f)", id, name, price);
    }
}


class PaymentService {
   
    public boolean processPayment(double amount) {
        System.out.println("\n[PAYMENT] Initiating payment request...");

        if (amount <= 0) {
            System.err.println("[PAYMENT FAILED] Amount must be positive.");
            return false;
        }

        try {
            // Simulate network latency and processing time
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simple success logic: always successful if amount > 0
        System.out.printf("[PAYMENT SUCCESS] Transaction approved for $%.2f. ID: %s.\n",
                          amount, java.util.UUID.randomUUID().toString().substring(0, 8));
        return true;
    }
}



class InventoryManager {
    private final List<Product> products = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1); // Used for unique IDs

    public InventoryManager() {
        // Seed initial data
        products.add(new Product(idGenerator.getAndIncrement(), "Java Mug", 15.99));
        products.add(new Product(idGenerator.getAndIncrement(), "IDE License", 199.00));
        products.add(new Product(idGenerator.getAndIncrement(), "Coffee Beans (L)", 25.50));
    }

    public Product createProduct(String name, double price) {
        long newId = idGenerator.getAndIncrement();
        Product product = new Product(newId, name, price);
        products.add(product);
        return product;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Optional<Product> getProductById(long id) {
        return products.stream()
                .filter(p -> p.id() == id)
                .findFirst();
    }

    public boolean updateProduct(long id, String newName, double newPrice) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).id() == id) {
                products.set(i, new Product(id, newName, newPrice));
                return true;
            }
        }
        return false;
    }

   
    public boolean deleteProduct(long id) {
        return products.removeIf(p -> p.id() == id);
    }
}


public class SimpleCrudApp {

    private final InventoryManager inventoryManager = new InventoryManager();
    private final PaymentService paymentService = new PaymentService();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SimpleCrudApp app = new SimpleCrudApp();
        app.run();
    }

    private void run() {
        System.out.println("--- Welcome to the Simple Java CRUD & Payment App ---");
        boolean running = true;
        while (running) {
            displayMenu();
            if (scanner.hasNextLine()) {
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> createProduct();
                        case "2" -> readAllProducts();
                        case "3" -> updateProduct();
                        case "4" -> deleteProduct();
                        case "5" -> performCheckout();
                        case "6" -> running = false;
                        default -> System.out.println("Invalid choice. Please try again.");
                    }
                } catch (Exception e) {
                    System.err.println("An unexpected error occurred: " + e.getMessage());
                }
            }
        }
        System.out.println("Thank you for using the application. Goodbye!");
    }

    private void displayMenu() {
        System.out.println("\n=============================================");
        System.out.println("Please choose an action (Enter number):");
        System.out.println("1. Create New Product");
        System.out.println("2. View All Products (Read)");
        System.out.println("3. Update Product Details");
        System.out.println("4. Delete Product");
        System.out.println("---------------------------------------------");
        System.out.println("5. Perform Checkout (Payment Gateway Test)");
        System.out.println("6. Exit");
        System.out.println("=============================================");
        System.out.print("Your choice: ");
    }



    private void createProduct() {
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Product Price (e.g., 25.99): $");
        double price = getDoubleInput();

        if (price >= 0) {
            Product newProduct = inventoryManager.createProduct(name, price);
            System.out.println("\n[SUCCESS] Product created: " + newProduct);
        } else {
            System.out.println("[FAILED] Price must be non-negative.");
        }
    }

    private void readAllProducts() {
        List<Product> products = inventoryManager.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("\n[INFO] No products currently in inventory.");
            return;
        }

        System.out.println("\n--- Current Inventory (Total: " + products.size() + ") ---");
        products.forEach(System.out::println);
        System.out.println("-------------------------------------------------");
    }

    private void updateProduct() {
        readAllProducts();
        System.out.print("Enter ID of product to update: ");
        long id = getLongInput();
        if (id == -1) return;

        Optional<Product> existing = inventoryManager.getProductById(id);
        if (existing.isEmpty()) {
            System.out.println("[FAILED] Product with ID " + id + " not found.");
            return;
        }

        System.out.print("Enter New Name (current: " + existing.get().name() + "): ");
        String newName = scanner.nextLine();
        System.out.print("Enter New Price (current: $" + existing.get().price() + "): $");
        double newPrice = getDoubleInput();

        if (newPrice >= 0) {
            if (inventoryManager.updateProduct(id, newName, newPrice)) {
                System.out.println("\n[SUCCESS] Product ID " + id + " updated successfully.");
            } else {
                 // Should theoretically not happen if getProductById succeeded
                 System.out.println("\n[ERROR] Update failed for an unknown reason.");
            }
        } else {
            System.out.println("[FAILED] Price must be non-negative. Update cancelled.");
        }
    }

    private void deleteProduct() {
        readAllProducts();
        System.out.print("Enter ID of product to delete: ");
        long id = getLongInput();
        if (id == -1) return;

        if (inventoryManager.deleteProduct(id)) {
            System.out.println("\n[SUCCESS] Product ID " + id + " deleted successfully.");
        } else {
            System.out.println("\n[FAILED] Product with ID " + id + " not found.");
        }
    }

  

    private void performCheckout() {
        readAllProducts();
        if (inventoryManager.getAllProducts().isEmpty()) {
            System.out.println("\n[INFO] No items to purchase. Create some products first!");
            return;
        }

        System.out.print("Enter the total amount to charge (e.g., 50.00): $");
        double amount = getDoubleInput();
        if (amount == -1 || amount <= 0) {
             System.out.println("\n[INFO] Checkout cancelled. Amount must be positive.");
             return;
        }

        // 1. Call the simulated payment gateway service
        boolean success = paymentService.processPayment(amount);

        // 2. Handle the result
        if (success) {
            System.out.println("\n[CHECKOUT COMPLETE] Funds received. Order processing started.");
        } else {
            System.out.println("\n[CHECKOUT FAILED] Payment was declined. Please try again.");
        }
    }

    private long getLongInput() {
        if (scanner.hasNextLong()) {
            long input = scanner.nextLong();
            scanner.nextLine(); // Consume newline
            return input;
        } else {
            System.err.println("Invalid input. Please enter a valid whole number.");
            scanner.nextLine(); // Consume the invalid input line
            return -1;
        }
    }

    private double getDoubleInput() {
        if (scanner.hasNextDouble()) {
            double input = scanner.nextDouble();
            scanner.nextLine(); // Consume newline
            return input;
        } else {
            System.err.println("Invalid input. Please enter a valid decimal number.");
            scanner.nextLine(); // Consume the invalid input line
            return -1.0;
        }
    }
}

package inclasspgms;
import java.util.ArrayList;
import java.util.Scanner;
 
// ─── MenuItem ───────────────────────────────────────────────
class MenuItem {
    private int id;
    private String name;
    private String category;
    private double price;
 
    public MenuItem(int id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }
 
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
 
    public void display() {
        System.out.printf("  [%d] %-22s %-15s Rs. %.2f%n", id, name, category, price);
    }
}
 
// ─── Cart ────────────────────────────────────────────────────
class Cart {
    private ArrayList<MenuItem> items = new ArrayList<>();
 
    public void addItem(MenuItem item) {
        items.add(item);
        System.out.println("  ✔ \"" + item.getName() + "\" added to cart.");
    }
 
    public void removeByPosition(int position) {
        if (position < 1 || position > items.size()) {
            System.out.println("  Invalid position.");
            return;
        }
        System.out.println("  Removed \"" + items.get(position - 1).getName() + "\" from cart.");
        items.remove(position - 1);
    }

    public void removeByName(String name) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equalsIgnoreCase(name)) {
                System.out.println("  Removed \"" + items.get(i).getName() + "\" from cart.");
                items.remove(i);
                return;
            }
        }
        System.out.println("  Item not found in cart.");
    }
 
    public void viewCart() {
        if (items.isEmpty()) { System.out.println("  Cart is empty."); return; }
        System.out.println("\n  --- Your Cart ---");
        System.out.printf("  %-22s %s%n", "Item", "Price");
        System.out.println("  " + "-".repeat(35));
        for (MenuItem item : items)
            System.out.printf("  %-22s Rs. %.2f%n", item.getName(), item.getPrice());
        System.out.println("  " + "-".repeat(35));
        System.out.printf("  %-22s Rs. %.2f%n", "TOTAL", getTotal());
    }
 
    public double getTotal() {
        double total = 0;
        for (MenuItem item : items) total += item.getPrice();
        return total;
    }
 
    public ArrayList<MenuItem> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }
}
 
// ─── Order ───────────────────────────────────────────────────
class Order {
    private static int counter = 1000;
    private int orderId;
    private String customerName;
    private ArrayList<MenuItem> items;
    private double total;
    private String status;
    private String gender;
    private boolean applyServiceCharge = true;
    public void removeServiceCharge() { applyServiceCharge = false; }

    public Order(String customerName, String gender, Cart cart) {
        this.orderId = ++counter;
        this.customerName = customerName;
        this.gender = gender;
        this.items = new ArrayList<>(cart.getItems());
        this.total = cart.getTotal();
        this.status = "Confirmed";
    }
 
    public void printReceipt() {
        double subtotal = total;
     // Pass gender into Order constructor and use it here
        double discountRate = gender.equalsIgnoreCase("female") ? 0.10 : 0.02;
        double discount = Math.round(subtotal * discountRate * 100.0) / 100.0;
        String discountLabel = gender.equalsIgnoreCase("female") ? "Discount (5% - Female)" : "Discount (2%)";
        double discountedTotal = subtotal - discount;
        double cgst = Math.round(discountedTotal * 0.025 * 100.0) / 100.0;  // 2.5% CGST
        double sgst = Math.round(discountedTotal * 0.025 * 100.0) / 100.0;  // 2.5% SGST
        double serviceCharge = applyServiceCharge ? Math.round(discountedTotal * 0.02 * 100.0) / 100.0 : 0.00;
        double grandTotal = discountedTotal + cgst + sgst + serviceCharge;

        System.out.println("\n  ========== ORDER RECEIPT ==========");
        System.out.println("  Order ID : #" + orderId);
        System.out.println("  Customer : " + customerName);
        System.out.println("  Status   : " + status);
        System.out.println("  ------------------------------------");
        for (MenuItem item : items)
            System.out.printf("  %-22s Rs. %.2f%n", item.getName(), item.getPrice());
        System.out.println("  ------------------------------------");
        System.out.printf("  %-22s Rs. %.2f%n", "Subtotal", subtotal);
        System.out.printf("  %-22s Rs. %.2f%n", discountLabel, -discount);
        System.out.printf("  %-22s Rs. %.2f%n", "After Discount", discountedTotal);
        System.out.printf("  %-22s Rs. %.2f%n", "CGST (2.5%)", cgst);
        System.out.printf("  %-22s Rs. %.2f%n", "SGST (2.5%)", sgst);
        if (applyServiceCharge)
            System.out.printf("  %-22s Rs. %.2f%n", "Service Charge (2%)", serviceCharge);
        else
            System.out.printf("  %-22s %s%n", "Service Charge", "Waived");
        System.out.println("  ------------------------------------");
        System.out.printf("  %-22s Rs. %.2f%n", "GRAND TOTAL", grandTotal);
        System.out.println("  ====================================\n");
    }
    public String getReceiptText() {
        double subtotal = total;
        double discountRate = gender.equalsIgnoreCase("female") ? 0.10 : 0.02;
        double discount = Math.round(subtotal * discountRate * 100.0) / 100.0;
        double discountedTotal = subtotal - discount;
        double cgst = Math.round(discountedTotal * 0.025 * 100.0) / 100.0;
        double sgst = Math.round(discountedTotal * 0.025 * 100.0) / 100.0;
        double serviceCharge = applyServiceCharge ? Math.round(discountedTotal * 0.02 * 100.0) / 100.0 : 0.00;
        double grandTotal = discountedTotal + cgst + sgst + serviceCharge;

        String label = gender.equalsIgnoreCase("female") ? "Discount (10%-Female)" : "Discount (2%)";
        return  "Order #" + orderId + "\n" +
                "Customer : " + customerName + "\n" +
                "--------------------------------\n" +
                items.stream().map(i -> String.format("%-20s Rs.%.2f%n", i.getName(), i.getPrice())).reduce("", String::concat) +
                "--------------------------------\n" +
                String.format("%-20s Rs.%.2f%n", "Subtotal", subtotal) +
                String.format("%-20s Rs.%.2f%n", label, -discount) +
                String.format("%-20s Rs.%.2f%n", "CGST (2.5%)", cgst) +
                String.format("%-20s Rs.%.2f%n", "SGST (2.5%)", sgst) +
                String.format("%-20s Rs.%.2f%n", "Service Charge", serviceCharge) +
                "--------------------------------\n" +
                String.format("%-20s Rs.%.2f%n", "GRAND TOTAL", grandTotal);
    }
 
    public int getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public double getTotal() { return total; }
}
 
// ─── User (abstract) ─────────────────────────────────────────
abstract class User {
    protected String name;
    protected String email;
    protected String password;
 
    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
 
    public String getName() { return name; }
 
    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }
 
    public abstract void showMenu();
}
 
// ─── Customer (extends User) ──────────────────────────────────
class Customer extends User {
    private Cart cart = new Cart();
    private ArrayList<Order> orderHistory = new ArrayList<>();
    private String gender;

    public Customer(String name, String email, String password, String gender) {
        super(name, email, password);
        this.gender = gender;
    }

    public String getGender() { return gender; }
 
    public Cart getCart() { return cart; }
 
    public Order placeOrder() {
        if (cart.isEmpty()) {
            System.out.println("  Cart is empty! Add items first.");
            return null;
        }
        Order order = new Order(name, gender, cart);
        orderHistory.add(order);
        cart.clear();
        return order;
    }
 
    public void viewOrderHistory() {
        if (orderHistory.isEmpty()) { System.out.println("  No orders yet."); return; }
        System.out.println("\n  --- Order History ---");
        for (Order o : orderHistory)
            System.out.println("  Order #" + o.getOrderId() + " | " + o.getStatus() + " | Rs. " + o.getTotal());
    }
    public String getOrderHistoryText() {
        if (orderHistory.isEmpty()) return "No orders placed yet.";
        StringBuilder sb = new StringBuilder();
        for (Order o : orderHistory) {
            sb.append("Order #").append(o.getOrderId())
              .append(" | Status: ").append(o.getStatus())
              .append(" | Total: Rs.").append(o.getTotal())
              .append("\n");
        }
        return sb.toString();
    }
 
    @Override
    public void showMenu() {
        System.out.println("\n  1. View Menu");
        System.out.println("  2. Add Item to Cart");
        System.out.println("  3. View Cart");
        System.out.println("  4. Remove Item from Cart");
        System.out.println("  5. Place Order");
        System.out.println("  6. Order History");
        System.out.println("  7. Logout");
        System.out.println("  8. Waive Service Charge");
    }
}
 
// ─── Restaurant ───────────────────────────────────────────────
class Restaurant {
    private String name;
    private ArrayList<MenuItem> menu = new ArrayList<>();
    public ArrayList<MenuItem> getMenuItems() { return menu; }
 
    public Restaurant(String name) {
        this.name = name;
        menu.add(new MenuItem(1,  "Veg Biryani",          "Rice",        120.00));
        menu.add(new MenuItem(2,  "Chicken Biryani",       "Rice",        180.00));
        menu.add(new MenuItem(3,  "Paneer Butter Masala",  "Main Course", 160.00));
        menu.add(new MenuItem(4,  "Dal Tadka",             "Main Course", 100.00));
        menu.add(new MenuItem(5,  "Butter Naan",           "Bread",        30.00));
        menu.add(new MenuItem(6,  "Chapati",               "Bread",        15.00));
        menu.add(new MenuItem(7,  "Gulab Jamun",           "Dessert",      50.00));
        menu.add(new MenuItem(8,  "Mango Lassi",           "Drinks",       60.00));
        menu.add(new MenuItem(9,  "Cold Coffee",           "Drinks",       80.00));
        menu.add(new MenuItem(10, "Veg Burger",            "Fast Food",   110.00));
    }
 
    public void displayMenu() {
        System.out.println("\n  ══════════ " + name + " Menu ══════════");
        System.out.printf("  %-4s %-22s %-15s %s%n", "ID", "Item", "Category", "Price");
        System.out.println("  " + "─".repeat(52));
        for (MenuItem item : menu) item.display();
        System.out.println("  " + "═".repeat(52));
    }
 
    public MenuItem findItem(int id) {
        for (MenuItem item : menu)
            if (item.getId() == id) return item;
        return null;
    }
}

public class FoodOrderingSystem {
	static Scanner sc = new Scanner(System.in);
    static Restaurant restaurant = new Restaurant("Campus Canteen");
	public static void main(String[] args) {
		System.out.println("╔══════════════════════════════════╗");
        System.out.println("║      FOOD ORDERING SYSTEM        ║");
        System.out.println("║      OOPJ Mini Project           ║");
        System.out.println("╚══════════════════════════════════╝");
 
        ArrayList<Customer> users = new ArrayList<>();
        users.add(new Customer("Rahul",   "rahul@gmail.com",  "1234", "male"));
        users.add(new Customer("Priya",   "priya@gmail.com",  "5678", "female"));
        users.add(new Customer("Arun",    "arun@gmail.com",   "9999", "male"));

        System.out.println("\n  --- Login ---");
        System.out.print("  Email    : ");
        String email = sc.nextLine();
        System.out.print("  Password : ");
        String password = sc.nextLine();

        Customer customer = null;
        for (Customer u : users) {
            if (u.login(email, password)) {
                customer = u;
                break;
            }
        }

        if (customer == null) {
            System.out.println("\n  Invalid credentials! Exiting.");
            return;
        }
        System.out.println("\n  Welcome, " + customer.getName() + "!");
 
        boolean running = true;
        Order lastOrder = null;
        while (running) {
            customer.showMenu();
            System.out.print("  Enter choice: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("  Enter a valid number.");
                continue;
            }
 
            switch (choice) {
                case 1: restaurant.displayMenu(); break;
                case 2:
                    restaurant.displayMenu();
                    System.out.print("  Enter Item ID: ");
                    try {
                        int id = Integer.parseInt(sc.nextLine());
                        MenuItem item = restaurant.findItem(id);
                        if (item != null) customer.getCart().addItem(item);
                        else System.out.println("  Item not found.");
                    } catch (NumberFormatException e) { System.out.println("  Invalid ID."); }
                    break;
                case 3: customer.getCart().viewCart(); break;
                case 4:
                    customer.getCart().viewCart();
                    System.out.println("  Remove by: 1. Position in cart   2. Name");
                    System.out.print("  Choice: ");
                    String removeChoice = sc.nextLine();
                    if (removeChoice.equals("1")) {
                        System.out.print("  Enter position number: ");
                        try {
                            int pos = Integer.parseInt(sc.nextLine());
                            customer.getCart().removeByPosition(pos);
                        } catch (NumberFormatException e) { System.out.println("  Invalid input."); }
                    } else {
                        System.out.print("  Enter item name: ");
                        String itemName = sc.nextLine();
                        customer.getCart().removeByName(itemName);
                    }
                    break;
                case 5:
                    lastOrder = customer.placeOrder();
                    if (lastOrder != null) lastOrder.printReceipt();
                    break;
                case 6: customer.viewOrderHistory(); break;
                case 7:
                    System.out.println("\n  Thank you! Goodbye.");
                    running = false;
                    break;
                case 8:
                    if (lastOrder != null) {
                        lastOrder.removeServiceCharge();
                        System.out.println("  Service charge removed!");
                        lastOrder.printReceipt();
                    } else {
                        System.out.println("  No order placed yet.");
                    }
                    break;
                default: System.out.println("  Invalid choice.");
            }
        }
        sc.close();

	}

}

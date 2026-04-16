package inclasspgms;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class FoodOrderingGUI {
	static ArrayList<Customer> users = new ArrayList<>();
    static Restaurant restaurant = new Restaurant("Campus Canteen");
    static Customer loggedInUser = null;
	public static void main(String[] args) {
		users.add(new Customer("Rahul", "rahul@gmail.com", "1234", "male"));
        users.add(new Customer("Priya", "priya@gmail.com", "5678", "female"));
 
        showLoginScreen();
    }
 
    static void showLoginScreen() {
        JFrame frame = new JFrame("Food Ordering System - Login");
        frame.setSize(350, 220);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(5, 2, 10, 10));
 
        JLabel emailLabel = new JLabel("  Email:");
        JTextField emailField = new JTextField();
        JLabel passLabel = new JLabel("  Password:");
        JPasswordField passField = new JPasswordField();
        JLabel msg = new JLabel("");
        JButton loginBtn = new JButton("Login");
 
        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());
            for (Customer u : users) {
                if (u.login(email, pass)) {
                    loggedInUser = u;
                    frame.dispose();
                    showMainScreen();
                    return;
                }
            }
            msg.setText("  Invalid credentials!");
        });
 
        frame.add(emailLabel);   frame.add(emailField);
        frame.add(passLabel);    frame.add(passField);
        frame.add(msg);          frame.add(loginBtn);
        frame.setVisible(true);
    }
 
    static void showMainScreen() {
        JFrame frame = new JFrame("Food Ordering - " + loggedInUser.getName());
        frame.setSize(650, 520);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
 
        // ── Menu list (left) ──────────────────────────────────
        DefaultListModel<String> menuModel = new DefaultListModel<>();
        restaurant.getMenuItems().forEach(item ->
            menuModel.addElement("[" + item.getId() + "] " + item.getName() + " - Rs." + item.getPrice()));
        JList<String> menuList = new JList<>(menuModel);
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
 
        // ── Cart list (right) ─────────────────────────────────
        DefaultListModel<String> cartModel = new DefaultListModel<>();
        JList<String> cartList = new JList<>(cartModel);
 
        // ── Service charge checkbox ───────────────────────────
        JCheckBox serviceChargeBox = new JCheckBox("Apply Service Charge (2%)", true);
 
        // ── Total label ───────────────────────────────────────
        JLabel totalLabel = new JLabel("Total: Rs. 0.00");
 
        // ── Buttons ───────────────────────────────────────────
        JButton addBtn        = new JButton("Add to Cart →");
        JButton removeBtn     = new JButton("Remove from Cart");
        JButton orderBtn      = new JButton("Place Order");
        JButton historyBtn    = new JButton("Order History");
 
        // Add to cart
        addBtn.addActionListener(e -> {
            int index = menuList.getSelectedIndex();
            if (index == -1) {
                JOptionPane.showMessageDialog(frame, "Select an item from the menu first!");
                return;
            }
            MenuItem item = restaurant.getMenuItems().get(index);
            loggedInUser.getCart().addItem(item);
            cartModel.addElement(item.getName() + " - Rs." + item.getPrice());
            totalLabel.setText("Total: Rs. " + loggedInUser.getCart().getTotal());
        });
 
        // Remove from cart
        removeBtn.addActionListener(e -> {
            int index = cartList.getSelectedIndex();
            if (index == -1) {
                JOptionPane.showMessageDialog(frame, "Select an item from the cart first!");
                return;
            }
            loggedInUser.getCart().removeByPosition(index + 1);
            cartModel.remove(index);
            totalLabel.setText("Total: Rs. " + loggedInUser.getCart().getTotal());
        });
 
        // Place order
        orderBtn.addActionListener(e -> {
            if (loggedInUser.getCart().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Cart is empty! Add items first.");
                return;
            }
            Order order = loggedInUser.placeOrder();
            if (order == null) return;
 
            // Apply or remove service charge based on checkbox
            if (!serviceChargeBox.isSelected()) {
                order.removeServiceCharge();
            }
 
            cartModel.clear();
            totalLabel.setText("Total: Rs. 0.00");
 
            // Show receipt in a scrollable popup
            JTextArea receiptArea = new JTextArea(order.getReceiptText());
            receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
            receiptArea.setEditable(false);
            JScrollPane scroll = new JScrollPane(receiptArea);
            scroll.setPreferredSize(new Dimension(380, 300));
            JOptionPane.showMessageDialog(frame, scroll, "Order Receipt", JOptionPane.INFORMATION_MESSAGE);
        });
 
        // Order history
        historyBtn.addActionListener(e -> {
            String history = loggedInUser.getOrderHistoryText();
            JTextArea historyArea = new JTextArea(history);
            historyArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
            historyArea.setEditable(false);
            JScrollPane scroll = new JScrollPane(historyArea);
            scroll.setPreferredSize(new Dimension(380, 300));
            JOptionPane.showMessageDialog(frame, scroll, "Order History", JOptionPane.INFORMATION_MESSAGE);
        });
 
        // ── Layout ────────────────────────────────────────────
        JPanel leftPanel  = new JPanel(new BorderLayout());
        JPanel rightPanel = new JPanel(new BorderLayout());
        JPanel rightBottom = new JPanel(new BorderLayout());
        JPanel btnPanel   = new JPanel(new GridLayout(1, 4, 8, 0));
 
        leftPanel.add(new JLabel("  Menu"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(menuList), BorderLayout.CENTER);
 
        rightBottom.add(serviceChargeBox, BorderLayout.NORTH);
        rightBottom.add(totalLabel, BorderLayout.SOUTH);
 
        rightPanel.add(new JLabel("  Cart"), BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(cartList), BorderLayout.CENTER);
        rightPanel.add(rightBottom, BorderLayout.SOUTH);
 
        btnPanel.add(addBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(orderBtn);
        btnPanel.add(historyBtn);
 
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(320);
 
        frame.add(split, BorderLayout.CENTER);
        frame.add(btnPanel, BorderLayout.SOUTH);
        frame.setVisible(true);

	}

}

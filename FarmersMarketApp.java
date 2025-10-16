import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class FarmersMarketApp extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private Connection conn;
    private int userId = -1;
    private String userType = "";

    public FarmersMarketApp() {
        setTitle("Farmers Market");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Connect to DB
        connectDB();

        // Layout setup
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add screens
        mainPanel.add(homePanel(), "home");
        mainPanel.add(registerPanel(), "register");
        mainPanel.add(loginPanel(), "login");
        mainPanel.add(sellPanel(), "sell");
        mainPanel.add(buyPanel(), "buy");
        mainPanel.add(checkoutPanel(), "checkout");
        mainPanel.add(reviewPanel(), "review");

        add(mainPanel);
        cardLayout.show(mainPanel, "home");
    }

    // ---------- Database Connection ----------
    private void connectDB() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/farmers_market",
                    "root",
                    "Rak&5710"
            );
            System.out.println("Connected to MySQL");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }
    }

    // ---------- Home Panel ----------
    private JPanel homePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        JLabel lbl = new JLabel("Welcome to Farmers Market", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));

        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        JButton sell = new JButton("Sell Produce");
        JButton buy = new JButton("Buy Produce");
        JButton review = new JButton("Review");
        JButton checkout = new JButton("Checkout");

        login.addActionListener(e -> cardLayout.show(mainPanel, "login"));
        register.addActionListener(e -> cardLayout.show(mainPanel, "register"));
        sell.addActionListener(e -> cardLayout.show(mainPanel, "sell"));
        buy.addActionListener(e -> cardLayout.show(mainPanel, "buy"));
        review.addActionListener(e -> cardLayout.show(mainPanel, "review"));
        checkout.addActionListener(e -> cardLayout.show(mainPanel, "checkout"));

        panel.add(lbl);
        panel.add(login);
        panel.add(register);
        panel.add(sell);
        panel.add(buy);
        panel.add(review);
        panel.add(checkout);
        return panel;
    }

    // ---------- Registration Panel ----------
    private JPanel registerPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField contact = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"farmer", "consumer"});
        JButton register = new JButton("Register");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Name:"));
        panel.add(name);
        panel.add(new JLabel("Email:"));
        panel.add(email);
        panel.add(new JLabel("Password:"));
        panel.add(password);
        panel.add(new JLabel("Contact No:"));
        panel.add(contact);
        panel.add(new JLabel("User Type:"));
        panel.add(type);
        panel.add(register);
        panel.add(back);

        register.addActionListener(e -> {
            try {
                String table = type.getSelectedItem().equals("farmer") ? "Farmers" : "Consumers";
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO " + table + " (name, email, password, contact_number) VALUES (?, ?, ?, ?)");
                ps.setString(1, name.getText());
                ps.setString(2, email.getText());
                ps.setString(3, new String(password.getPassword()));
                ps.setString(4, contact.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Registration successful!");
                cardLayout.show(mainPanel, "login");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Login Panel ----------
    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JComboBox<String> type = new JComboBox<>(new String[]{"farmer", "consumer"});
        JButton login = new JButton("Login");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Email:"));
        panel.add(email);
        panel.add(new JLabel("Password:"));
        panel.add(password);
        panel.add(new JLabel("User Type:"));
        panel.add(type);
        panel.add(login);
        panel.add(back);

        login.addActionListener(e -> {
            try {
                String table = type.getSelectedItem().equals("farmer") ? "Farmers" : "Consumers";
                String idField = table.equals("Farmers") ? "farmer_id" : "consumer_id";
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM " + table + " WHERE email=? AND password=?");
                ps.setString(1, email.getText());
                ps.setString(2, new String(password.getPassword()));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt(idField);
                    userType = (String) type.getSelectedItem();
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    cardLayout.show(mainPanel, "home");
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Sell Produce ----------
    private JPanel sellPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField region = new JTextField();
        JTextField date = new JTextField();
        JTextField type = new JTextField();
        JTextField qty = new JTextField();
        JButton sell = new JButton("Post");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Name:")); panel.add(name);
        panel.add(new JLabel("Price:")); panel.add(price);
        panel.add(new JLabel("Region:")); panel.add(region);
        panel.add(new JLabel("Harvest Date (YYYY-MM-DD):")); panel.add(date);
        panel.add(new JLabel("Type:")); panel.add(type);
        panel.add(new JLabel("Quantity:")); panel.add(qty);
        panel.add(sell); panel.add(back);

        sell.addActionListener(e -> {
            if (!"farmer".equals(userType)) {
                JOptionPane.showMessageDialog(this, "Login as a farmer first!");
                return;
            }
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Products (farmer_id, name, price, region_of_growth, harvest_date, type, quantity) VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setInt(1, userId);
                ps.setString(2, name.getText());
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.setString(4, region.getText());
                ps.setString(5, date.getText());
                ps.setString(6, type.getText());
                ps.setInt(7, Integer.parseInt(qty.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Produce posted successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Buy Produce ----------
    private JPanel buyPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JButton refresh = new JButton("Refresh Products");
        JButton back = new JButton("Back");
        JTable table = new JTable();

        refresh.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM Products");
                ResultSet rs = ps.executeQuery();
                table.setModel(buildTableModel(rs));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        JPanel top = new JPanel();
        top.add(refresh);
        top.add(back);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Checkout ----------
    private JPanel checkoutPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JTextField order = new JTextField();
        JTextField account = new JTextField();
        JTextField cvv = new JTextField();
        JButton pay = new JButton("Pay");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Order ID:"));
        panel.add(order);
        panel.add(new JLabel("Bank Account:"));
        panel.add(account);
        panel.add(new JLabel("CVV:"));
        panel.add(cvv);
        panel.add(pay);
        panel.add(back);

        pay.addActionListener(e -> {
            if (!"consumer".equals(userType)) {
                JOptionPane.showMessageDialog(this, "Login as a consumer first!");
                return;
            }
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO PaymentDetails (order_id, bank_account, cvv) VALUES (?, ?, ?)");
                ps.setString(1, order.getText());
                ps.setString(2, account.getText());
                ps.setString(3, cvv.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Payment successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Review ----------
    private JPanel reviewPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JTextField order = new JTextField();
        JTextField rating = new JTextField();
        JTextField comment = new JTextField();
        JButton post = new JButton("Submit");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Order ID:"));
        panel.add(order);
        panel.add(new JLabel("Rating (1-5):"));
        panel.add(rating);
        panel.add(new JLabel("Comment:"));
        panel.add(comment);
        panel.add(post);
        panel.add(back);

        post.addActionListener(e -> {
            if (!"consumer".equals(userType)) {
                JOptionPane.showMessageDialog(this, "Login as a consumer first!");
                return;
            }
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Reviews (order_id, rating, comment) VALUES (?, ?, ?)");
                ps.setString(1, order.getText());
                ps.setInt(2, Integer.parseInt(rating.getText()));
                ps.setString(3, comment.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Review submitted!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        return panel;
    }

    // ---------- Helper to make JTable from ResultSet ----------
    private static javax.swing.table.TableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        Vector<String> columnNames = new Vector<>();
        int columnCount = metaData.getColumnCount();
        for (int i = 1; i <= columnCount; i++)
            columnNames.add(metaData.getColumnName(i));

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++)
                row.add(rs.getObject(i));
            data.add(row);
        }

        return new javax.swing.table.DefaultTableModel(data, columnNames);
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FarmersMarketApp().setVisible(true));
    }
}

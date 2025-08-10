import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.sql.*;
import java.util.Vector;

public class InventoryDashboard extends JFrame {

    // Colors for professional look
    private static final Color SIDEBAR_COLOR = new Color(52, 73, 94);
    private static final Color HEADER_COLOR = new Color(41, 128, 185);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color ACCENT_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(230, 126, 34);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);

    // Components
    private JPanel sidebarPanel;
    private JPanel mainPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel currentUserLabel;
    private JLabel currentTimeLabel;

    // Menu buttons
    private JButton dashboardBtn;
    private JButton productsBtn;
    private JButton stockBtn;
    private JButton lowStockBtn;
    private JButton suppliersBtn;
    private JButton logoutBtn;

    // Dashboard panels
    private JPanel dashboardPanel;
    private JPanel productsPanel;
    private JPanel stockPanel;
    private JPanel lowStockPanel;
    private JPanel suppliersPanel;

    // Products table and model
    private JTable productsTable;
    private DefaultTableModel productsTableModel;

    // Suppliers table and model
    private JTable suppliersTable;
    private DefaultTableModel suppliersTableModel;

    public InventoryDashboard() {
        initializeComponents();
        setupLayout();
        setupEventListeners();
        startTimeUpdater();
        setVisible(true);
    }

    private void initializeComponents() {
        setTitle("Inventory Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 700));

        // Initialize main components
        sidebarPanel = new JPanel();
        mainPanel = new JPanel();
        contentPanel = new JPanel();
        cardLayout = new CardLayout();

        // Initialize menu buttons
        dashboardBtn = createMenuButton("🏠 Dashboard", true);
        productsBtn = createMenuButton("📦 Products", false);
        stockBtn = createMenuButton("📊 Stock Management", false);
        lowStockBtn = createMenuButton("⚠️ Low Stock Alerts", false);
        suppliersBtn = createMenuButton("🏭 Suppliers", false);
        logoutBtn = createMenuButton("🚪 Logout", false);

        // Initialize panels
        dashboardPanel = createDashboardPanel();
        productsPanel = createProductsPanel();
        stockPanel = createStockPanel();
        lowStockPanel = createLowStockPanel();
        suppliersPanel = createSuppliersPanel();
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Setup sidebar
        setupSidebar();

        // Setup main panel
        setupMainPanel();

        add(sidebarPanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void setupSidebar() {
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setBackground(SIDEBAR_COLOR);
        sidebarPanel.setPreferredSize(new Dimension(250, 0));

        // Header section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(SIDEBAR_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Inventory System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        currentUserLabel = new JLabel("👤 Welcome, Admin");
        currentUserLabel.setForeground(Color.WHITE);
        currentUserLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        currentUserLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        currentTimeLabel = new JLabel();
        currentTimeLabel.setForeground(new Color(189, 195, 199));
        currentTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        currentTimeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(currentUserLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(currentTimeLabel);

        // Menu section
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_COLOR);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        menuPanel.add(dashboardBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(productsBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(stockBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(lowStockBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(suppliersBtn);
        menuPanel.add(Box.createVerticalGlue());
        menuPanel.add(logoutBtn);

        sidebarPanel.add(headerPanel, BorderLayout.NORTH);
        sidebarPanel.add(menuPanel, BorderLayout.CENTER);
    }

    private void setupMainPanel() {
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Header bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(HEADER_COLOR);
        headerBar.setPreferredSize(new Dimension(0, 60));
        headerBar.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel headerTitle = new JLabel("Dashboard");
        headerTitle.setForeground(Color.WHITE);
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));

        headerBar.add(headerTitle, BorderLayout.WEST);

        // Content panel with CardLayout
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(productsPanel, "products");
        contentPanel.add(stockPanel, "stock");
        contentPanel.add(lowStockPanel, "lowstock");
        contentPanel.add(suppliersPanel, "suppliers");

        mainPanel.add(headerBar, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Changed to BOLD and slightly smaller
        button.setForeground(Color.WHITE);
        button.setBackground(selected ? new Color(41, 128, 185) : SIDEBAR_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Increased padding
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        button.setOpaque(true); // Ensure button is fully opaque

        // Hover effect with better visibility
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.getBackground() == SIDEBAR_COLOR) {
                    button.setBackground(new Color(44, 62, 80));
                    button.setForeground(new Color(255, 255, 255)); // Ensure white text on hover
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.getBackground() != new Color(41, 128, 185)) {
                    button.setBackground(SIDEBAR_COLOR);
                    button.setForeground(Color.WHITE); // Ensure white text
                }
            }
        });

        return button;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        statsPanel.add(createStatsCard("Total Products", "1,234", "📦", ACCENT_COLOR));
        statsPanel.add(createStatsCard("Total Stock", "45,678", "📊", new Color(52, 152, 219)));
        statsPanel.add(createStatsCard("Low Stock Items", "23", "⚠️", WARNING_COLOR));
        statsPanel.add(createStatsCard("Suppliers", "56", "🏭", new Color(155, 89, 182)));

        // Recent activity
        JPanel activityPanel = createActivityPanel();

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(activityPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatsCard(String title, String value, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(CARD_COLOR);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(127, 140, 141));

        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.EAST);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Header with title and refresh button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Recent Activity");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);

        JButton refreshActivityBtn = new JButton("🔄");
        refreshActivityBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshActivityBtn.setBackground(new Color(52, 152, 219));
        refreshActivityBtn.setForeground(Color.WHITE);
        refreshActivityBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        refreshActivityBtn.setFocusPainted(false);
        refreshActivityBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshActivityBtn.setToolTipText("Refresh Activity");

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(refreshActivityBtn, BorderLayout.EAST);

        // Activity items with better styling
        String[][] activities = {
                {"✅", "Product stock updated", "Laptop HP Pavilion stock increased by 50 units", "2 minutes ago", "success"},
                {"📦", "New product added", "Wireless Mouse added to inventory", "15 minutes ago", "info"},
                {"⚠️", "Low stock alert", "USB Cable has only 5 units remaining", "1 hour ago", "warning"},
                {"🏭", "Supplier updated", "Tech Solutions Ltd. contact information updated", "2 hours ago", "info"},
                {"📊", "Stock adjustment", "Monitor Dell 24\" reduced by 2 units", "3 hours ago", "info"},
                {"🔄", "System backup", "Daily inventory backup completed successfully", "6 hours ago", "success"},
                {"📈", "Report generated", "Monthly stock report has been generated", "1 day ago", "info"}
        };

        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setBackground(CARD_COLOR);

        for (String[] activity : activities) {
            JPanel activityItem = createActivityItem(activity[0], activity[1], activity[2], activity[3], activity[4]);
            activityList.add(activityItem);
            activityList.add(Box.createVerticalStrut(5));
        }

        JScrollPane scrollPane = new JScrollPane(activityList);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CARD_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActivityItem(String icon, String title, String description, String time, String type) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(CARD_COLOR);
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)),
                BorderFactory.createEmptyBorder(12, 0, 12, 0)
        ));

        // Icon panel
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        iconPanel.setBackground(CARD_COLOR);
        iconPanel.setPreferredSize(new Dimension(40, 40));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconPanel.add(iconLabel);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(127, 140, 141));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(3));
        contentPanel.add(descLabel);

        // Time panel
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        timePanel.setBackground(CARD_COLOR);

        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Color code based on type
        switch (type) {
            case "success":
                timeLabel.setForeground(ACCENT_COLOR);
                break;
            case "warning":
                timeLabel.setForeground(WARNING_COLOR);
                break;
            case "error":
                timeLabel.setForeground(DANGER_COLOR);
                break;
            default:
                timeLabel.setForeground(new Color(127, 140, 141));
        }

        timePanel.add(timeLabel);

        // Add hover effect
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(248, 249, 250));
                iconPanel.setBackground(new Color(248, 249, 250));
                contentPanel.setBackground(new Color(248, 249, 250));
                timePanel.setBackground(new Color(248, 249, 250));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(CARD_COLOR);
                iconPanel.setBackground(CARD_COLOR);
                contentPanel.setBackground(CARD_COLOR);
                timePanel.setBackground(CARD_COLOR);
            }
        });

        item.add(iconPanel, BorderLayout.WEST);
        item.add(contentPanel, BorderLayout.CENTER);
        item.add(timePanel, BorderLayout.EAST);

        return item;
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        // Header with buttons
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(BACKGROUND_COLOR);

        JButton addProductBtn = new JButton("+ Add Product");
        styleActionButton(addProductBtn, ACCENT_COLOR);

        JButton refreshBtn = new JButton("🔄 Refresh");
        styleActionButton(refreshBtn, new Color(52, 152, 219));

        headerPanel.add(addProductBtn);
        headerPanel.add(refreshBtn);

        // Products table setup
        String[] columns = {"Product ID", "Product Name", "Category", "Price", "Quantity", "Min Quantity", "Supplier ID"};
        productsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        productsTable = createStyledTable(columns, new Object[0][0]);
        productsTable.setModel(productsTableModel);

        JScrollPane scrollPane = new JScrollPane(productsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        // Load products from database
        loadProductsFromDatabase();

        // Add event listeners
        addProductBtn.addActionListener(e -> showAddProductDialog());
        refreshBtn.addActionListener(e -> loadProductsFromDatabase());

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadProductsFromDatabase() {
        // Clear existing data
        productsTableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT product_id, name, category, price, quantity, min_quantity, supplier_id FROM products ORDER BY product_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("product_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("category"));
                row.add("$" + String.format("%.2f", rs.getDouble("price")));
                row.add(rs.getInt("quantity"));
                row.add(rs.getInt("min_quantity"));
                row.add(rs.getString("supplier_id"));
                productsTableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading products: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog(this, "Add New Product", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Title
        JLabel titleLabel = new JLabel("Add New Product");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Form fields
        JTextField productIdField = createFormField("Product ID");
        JTextField nameField = createFormField("Product Name");
        JTextField categoryField = createFormField("Category");
        JTextField priceField = createFormField("Price");
        JTextField quantityField = createFormField("Quantity");
        JTextField minQuantityField = createFormField("Minimum Quantity");
        JTextField supplierIdField = createFormField("Supplier ID");

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton saveBtn = new JButton("Save Product");
        styleActionButton(saveBtn, ACCENT_COLOR);

        JButton cancelBtn = new JButton("Cancel");
        styleActionButton(cancelBtn, new Color(108, 117, 125));

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        // Add components to main panel
        mainPanel.add(titleLabel);
        mainPanel.add(createFieldPanel("Product ID:", productIdField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Product Name:", nameField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Category:", categoryField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Price:", priceField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Quantity:", quantityField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Min Quantity:", minQuantityField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Supplier ID:", supplierIdField));
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);

        dialog.add(mainPanel, BorderLayout.CENTER);

        // Event listeners
        saveBtn.addActionListener(e -> {
            if (validateProductForm(productIdField, nameField, categoryField,
                    priceField, quantityField, minQuantityField, supplierIdField)) {

                if (saveProductToDatabase(
                        productIdField.getText().trim(),
                        nameField.getText().trim(),
                        categoryField.getText().trim(),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(quantityField.getText().trim()),
                        Integer.parseInt(minQuantityField.getText().trim()),
                        supplierIdField.getText().trim())) {

                    JOptionPane.showMessageDialog(dialog,
                            "Product added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadProductsFromDatabase(); // Refresh the table
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private JTextField createFormField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(Color.WHITE);
        return field;
    }

    private JPanel createFieldPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(BACKGROUND_COLOR);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(TEXT_COLOR);
        label.setPreferredSize(new Dimension(120, 30));

        panel.add(label, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private boolean validateProductForm(JTextField... fields) {
        // Check if required fields are filled (all except supplier_id which is optional)
        for (int i = 0; i < fields.length - 1; i++) { // Skip last field (supplier_id)
            if (fields[i].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all required fields",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                fields[i].requestFocus();
                return false;
            }
        }

        // Validate numeric fields
        try {
            Double.parseDouble(fields[3].getText().trim()); // price
            Integer.parseInt(fields[4].getText().trim()); // quantity
            Integer.parseInt(fields[5].getText().trim()); // min_quantity
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values for Price, Quantity, and Min Quantity",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean saveProductToDatabase(String productId, String name, String category,
                                          double price, int quantity, int minQuantity, String supplierId) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO products (product_id, name, category, price, quantity, min_quantity, supplier_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, productId);
            stmt.setString(2, name);
            stmt.setString(3, category);
            stmt.setDouble(4, price);
            stmt.setInt(5, quantity);
            stmt.setInt(6, minQuantity);

            // Handle empty supplier ID
            if (supplierId.trim().isEmpty()) {
                stmt.setNull(7, Types.VARCHAR);
            } else {
                stmt.setString(7, supplierId);
            }

            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this,
                        "Product ID already exists. Please use a different ID.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            } else if (e.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Supplier ID. Please check if the supplier exists or leave it empty.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error saving product: " + e.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    private JPanel createStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        // Header with buttons
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(BACKGROUND_COLOR);

        JButton increaseStockBtn = new JButton("📈 Increase Stock");
        styleActionButton(increaseStockBtn, ACCENT_COLOR);

        JButton decreaseStockBtn = new JButton("📉 Decrease Stock");
        styleActionButton(decreaseStockBtn, WARNING_COLOR);

        JButton refreshStockBtn = new JButton("🔄 Refresh");
        styleActionButton(refreshStockBtn, new Color(52, 152, 219));

        headerPanel.add(increaseStockBtn);
        headerPanel.add(decreaseStockBtn);
        headerPanel.add(refreshStockBtn);

        // Stock table setup - load from database
        String[] columns = {"Product ID", "Product Name", "Category", "Current Stock", "Min Stock", "Status"};
        DefaultTableModel stockTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable stockTable = createStyledTable(columns, new Object[0][0]);
        stockTable.setModel(stockTableModel);

        // Load stock data from database
        loadStockFromDatabase(stockTableModel);

        // Custom renderer for status column
        stockTable.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected && value != null) {
                    String status = value.toString();
                    if (status.equals("Low Stock")) {
                        c.setBackground(new Color(255, 248, 225));
                        setForeground(WARNING_COLOR);
                    } else if (status.equals("Out of Stock")) {
                        c.setBackground(new Color(254, 232, 232));
                        setForeground(DANGER_COLOR);
                    } else {
                        c.setBackground(new Color(232, 245, 233));
                        setForeground(ACCENT_COLOR);
                    }
                } else if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(stockTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        // Event listeners
        increaseStockBtn.addActionListener(e -> showStockAdjustmentDialog(stockTable, stockTableModel, true));
        decreaseStockBtn.addActionListener(e -> showStockAdjustmentDialog(stockTable, stockTableModel, false));
        refreshStockBtn.addActionListener(e -> {
            loadStockFromDatabase(stockTableModel);
            loadProductsFromDatabase(); // Also refresh products table
        });

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadStockFromDatabase(DefaultTableModel stockTableModel) {
        stockTableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT product_id, name, category, quantity, min_quantity FROM products ORDER BY product_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("product_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("category"));

                int quantity = rs.getInt("quantity");
                int minQuantity = rs.getInt("min_quantity");

                row.add(quantity);
                row.add(minQuantity);

                // Determine status
                String status;
                if (quantity == 0) {
                    status = "Out of Stock";
                } else if (quantity <= minQuantity) {
                    status = "Low Stock";
                } else {
                    status = "In Stock";
                }
                row.add(status);

                stockTableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading stock data: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStockAdjustmentDialog(JTable stockTable, DefaultTableModel stockTableModel, boolean isIncrease) {
        int selectedRow = stockTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a product to adjust stock",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productId = stockTable.getValueAt(selectedRow, 0).toString();
        String productName = stockTable.getValueAt(selectedRow, 1).toString();
        int currentStock = Integer.parseInt(stockTable.getValueAt(selectedRow, 3).toString());

        JDialog dialog = new JDialog(this, (isIncrease ? "Increase" : "Decrease") + " Stock", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Title
        JLabel titleLabel = new JLabel((isIncrease ? "Increase" : "Decrease") + " Stock for: " + productName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Current stock info
        JLabel currentStockLabel = new JLabel("Current Stock: " + currentStock + " units");
        currentStockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        currentStockLabel.setForeground(new Color(127, 140, 141));
        currentStockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Quantity field
        JTextField quantityField = createFormField("Quantity");
        JPanel quantityPanel = createFieldPanel("Quantity to " + (isIncrease ? "Add:" : "Remove:"), quantityField);

        // Reason field
        JTextField reasonField = createFormField("Reason");
        JPanel reasonPanel = createFieldPanel("Reason:", reasonField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton confirmBtn = new JButton("Confirm");
        styleActionButton(confirmBtn, isIncrease ? ACCENT_COLOR : WARNING_COLOR);

        JButton cancelBtn = new JButton("Cancel");
        styleActionButton(cancelBtn, new Color(108, 117, 125));

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        // Add components
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(currentStockLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(quantityPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(reasonPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);

        dialog.add(mainPanel, BorderLayout.CENTER);

        // Event listeners
        confirmBtn.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                String reason = reasonField.getText().trim();

                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please enter a valid positive quantity",
                            "Invalid Input",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!isIncrease && quantity > currentStock) {
                    JOptionPane.showMessageDialog(dialog,
                            "Cannot decrease stock by more than current stock (" + currentStock + ")",
                            "Invalid Quantity",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (updateStockInDatabase(productId, quantity, isIncrease, reason)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Stock " + (isIncrease ? "increased" : "decreased") + " successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadStockFromDatabase(stockTableModel);
                    loadProductsFromDatabase(); // Refresh products table too
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter a valid number for quantity",
                        "Invalid Input",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private boolean updateStockInDatabase(String productId, int quantity, boolean isIncrease, String reason) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE products SET quantity = quantity " + (isIncrease ? "+" : "-") + " ? WHERE product_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, quantity);
            stmt.setString(2, productId);

            int result = stmt.executeUpdate();

            // Optionally log the stock movement (you can create a stock_movements table)
            // logStockMovement(conn, productId, quantity, isIncrease, reason);

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error updating stock: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JPanel createLowStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        // Warning header
        JPanel warningPanel = new JPanel(new BorderLayout());
        warningPanel.setBackground(new Color(254, 245, 234));
        warningPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNING_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel warningLabel = new JLabel("⚠️ Products below minimum stock threshold");
        warningLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        warningLabel.setForeground(new Color(156, 93, 0));

        JButton refreshAlertsBtn = new JButton("🔄 Refresh Alerts");
        styleActionButton(refreshAlertsBtn, WARNING_COLOR);

        warningPanel.add(warningLabel, BorderLayout.WEST);
        warningPanel.add(refreshAlertsBtn, BorderLayout.EAST);

        // Low stock table - load from database
        String[] columns = {"Product ID", "Product Name", "Category", "Current Stock", "Min. Threshold", "Shortage", "Action Required"};
        DefaultTableModel lowStockTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable lowStockTable = createStyledTable(columns, new Object[0][0]);
        lowStockTable.setModel(lowStockTableModel);

        // Load low stock data from database
        loadLowStockFromDatabase(lowStockTableModel);

        // Highlight critical items
        lowStockTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    int currentStock = Integer.parseInt(table.getValueAt(row, 3).toString());
                    if (currentStock == 0) {
                        c.setBackground(new Color(254, 232, 232)); // Red for out of stock
                    } else {
                        c.setBackground(new Color(255, 248, 225)); // Yellow for low stock
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(lowStockTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        // Event listener for refresh button
        refreshAlertsBtn.addActionListener(e -> {
            loadLowStockFromDatabase(lowStockTableModel);
            updateWarningLabel(warningLabel, lowStockTableModel.getRowCount());
        });

        // Initial warning label update
        updateWarningLabel(warningLabel, lowStockTableModel.getRowCount());

        panel.add(warningPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadLowStockFromDatabase(DefaultTableModel lowStockTableModel) {
        lowStockTableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            // Query for products where current stock is less than or equal to minimum stock
            String sql = "SELECT product_id, name, category, quantity, min_quantity FROM products " +
                    "WHERE quantity <= min_quantity ORDER BY quantity ASC, product_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();

                String productId = rs.getString("product_id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                int quantity = rs.getInt("quantity");
                int minQuantity = rs.getInt("min_quantity");
                int shortage = minQuantity - quantity;

                row.add(productId);
                row.add(name);
                row.add(category != null ? category : "N/A");
                row.add(quantity);
                row.add(minQuantity);
                row.add(shortage);

                // Determine action required
                String actionRequired;
                if (quantity == 0) {
                    actionRequired = "CRITICAL - Out of Stock";
                } else if (quantity <= minQuantity * 0.2) { // Less than 20% of minimum
                    actionRequired = "URGENT - Reorder Now";
                } else {
                    actionRequired = "Reorder Soon";
                }
                row.add(actionRequired);

                lowStockTableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading low stock alerts: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateWarningLabel(JLabel warningLabel, int alertCount) {
        if (alertCount == 0) {
            warningLabel.setText("✅ All products have adequate stock levels");
            warningLabel.setForeground(ACCENT_COLOR);
        } else {
            warningLabel.setText("⚠️ " + alertCount + " product(s) below minimum stock threshold");
            warningLabel.setForeground(new Color(156, 93, 0));
        }
    }

    private JPanel createSuppliersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        // Header with buttons
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(BACKGROUND_COLOR);

        JButton addSupplierBtn = new JButton("+ Add Supplier");
        styleActionButton(addSupplierBtn, ACCENT_COLOR);

        JButton refreshBtn = new JButton("🔄 Refresh");
        styleActionButton(refreshBtn, new Color(52, 152, 219));

        JButton exportBtn = new JButton("📤 Export");
        styleActionButton(exportBtn, new Color(108, 117, 125));

        headerPanel.add(addSupplierBtn);
        headerPanel.add(refreshBtn);
        headerPanel.add(exportBtn);

        // Suppliers table setup
        String[] columns = {"Supplier ID", "Name", "Contact", "Email", "Address"};
        suppliersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        suppliersTable = createStyledTable(columns, new Object[0][0]);
        suppliersTable.setModel(suppliersTableModel);

        JScrollPane scrollPane = new JScrollPane(suppliersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        // Load suppliers from database
        loadSuppliersFromDatabase();

        // Add event listeners
        addSupplierBtn.addActionListener(e -> showAddSupplierDialog());
        refreshBtn.addActionListener(e -> loadSuppliersFromDatabase());
        exportBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Export functionality coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadSuppliersFromDatabase() {
        // Clear existing data
        suppliersTableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT supplier_id, name, contact, email, address FROM suppliers ORDER BY supplier_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("supplier_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("contact"));
                row.add(rs.getString("email"));
                row.add(rs.getString("address"));
                suppliersTableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading suppliers: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddSupplierDialog() {
        JDialog dialog = new JDialog(this, "Add New Supplier", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Title
        JLabel titleLabel = new JLabel("Add New Supplier");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Form fields
        JTextField supplierIdField = createFormField("Supplier ID");
        JTextField nameField = createFormField("Supplier Name");
        JTextField contactField = createFormField("Contact Person");
        JTextField emailField = createFormField("Email");
        JTextField addressField = createFormField("Address");

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton saveBtn = new JButton("Save Supplier");
        styleActionButton(saveBtn, ACCENT_COLOR);

        JButton cancelBtn = new JButton("Cancel");
        styleActionButton(cancelBtn, new Color(108, 117, 125));

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        // Add components to main panel
        mainPanel.add(titleLabel);
        mainPanel.add(createFieldPanel("Supplier ID:", supplierIdField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Supplier Name:", nameField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Contact Person:", contactField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Email:", emailField));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createFieldPanel("Address:", addressField));
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);

        dialog.add(mainPanel, BorderLayout.CENTER);

        // Event listeners
        saveBtn.addActionListener(e -> {
            if (validateSupplierForm(supplierIdField, nameField, contactField, emailField, addressField)) {
                if (saveSupplierToDatabase(
                        supplierIdField.getText().trim(),
                        nameField.getText().trim(),
                        contactField.getText().trim(),
                        emailField.getText().trim(),
                        addressField.getText().trim())) {

                    JOptionPane.showMessageDialog(dialog,
                            "Supplier added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadSuppliersFromDatabase(); // Refresh the table
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private boolean validateSupplierForm(JTextField supplierIdField, JTextField nameField,
                                         JTextField contactField, JTextField emailField,
                                         JTextField addressField) {
        // Check if required fields are filled
        if (supplierIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Supplier ID is required",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            supplierIdField.requestFocus();
            return false;
        }

        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Supplier Name is required",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return false;
        }

        // Validate email format if provided
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean saveSupplierToDatabase(String supplierId, String name, String contact,
                                           String email, String address) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO suppliers (supplier_id, name, contact, email, address) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, supplierId);
            stmt.setString(2, name);

            // Handle empty contact
            if (contact.trim().isEmpty()) {
                stmt.setNull(3, Types.VARCHAR);
            } else {
                stmt.setString(3, contact);
            }

            // Handle empty email
            if (email.trim().isEmpty()) {
                stmt.setNull(4, Types.VARCHAR);
            } else {
                stmt.setString(4, email);
            }

            // Handle empty address
            if (address.trim().isEmpty()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, address);
            }

            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this,
                        "Supplier ID already exists. Please use a different ID.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error saving supplier: " + e.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    private JTable createStyledTable(String[] columns, Object[][] data) {
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setGridColor(new Color(220, 221, 225));
        table.setSelectionBackground(new Color(52, 152, 219, 50));
        table.setSelectionForeground(TEXT_COLOR);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(245, 246, 250));
        table.getTableHeader().setForeground(TEXT_COLOR);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 221, 225)));

        return table;
    }

    private void styleActionButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            Color originalColor = backgroundColor;

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(originalColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });
    }

    private void setupEventListeners() {
        dashboardBtn.addActionListener(e -> switchToPanel("dashboard", "Dashboard", dashboardBtn));
        productsBtn.addActionListener(e -> switchToPanel("products", "Products", productsBtn));
        stockBtn.addActionListener(e -> switchToPanel("stock", "Stock Management", stockBtn));
        lowStockBtn.addActionListener(e -> switchToPanel("lowstock", "Low Stock Alerts", lowStockBtn));
        suppliersBtn.addActionListener(e -> switchToPanel("suppliers", "Suppliers", suppliersBtn));

        logoutBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (result == JOptionPane.YES_OPTION) {
                // Here you would typically close this window and show login window
                System.exit(0); // For demo purposes
            }
        });
    }

    private void switchToPanel(String panelName, String title, JButton selectedButton) {
        // Update header title
        Component[] components = ((JPanel) mainPanel.getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setText(title);
                break;
            }
        }

        // Switch panel
        cardLayout.show(contentPanel, panelName);

        // Update button states
        resetButtonStates();
        selectedButton.setBackground(new Color(41, 128, 185));
    }

    private void resetButtonStates() {
        JButton[] buttons = {dashboardBtn, productsBtn, stockBtn, lowStockBtn, suppliersBtn};
        for (JButton button : buttons) {
            button.setBackground(SIDEBAR_COLOR);
        }
    }

    private void startTimeUpdater() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss");
                currentTimeLabel.setText(sdf.format(new Date()));
            }
        });
        timer.start();

        // Set initial time
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss");
        currentTimeLabel.setText(sdf.format(new Date()));
    }

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new InventoryDashboard();
        });
    }
}
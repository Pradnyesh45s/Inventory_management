import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class RegistrationPage extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backToLoginButton;
    private JLabel titleLabel;
    private JPanel mainPanel;

    public RegistrationPage() {
        setTitle("Inventory Management System - Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen
        setLocationRelativeTo(null);

        // Create main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                Color color1 = new Color(91, 134, 229);
                Color color2 = new Color(54, 209, 220);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        initializeComponents();
        setupLayout();
        addEventListeners();

        add(mainPanel);
        setVisible(true);
    }

    private void initializeComponents() {
        // Title Label
        titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Username field
        usernameField = createStyledTextField("Choose a username");

        // Password field
        passwordField = createStyledPasswordField("Create password");

        // Confirm Password field
        confirmPasswordField = createStyledPasswordField("Confirm password");

        // Role ComboBox
        String[] roles = {"admin", "staff"};
        roleComboBox = createStyledComboBox(roles);

        // Register button
        registerButton = createStyledButton("CREATE ACCOUNT", new Color(46, 125, 50), Color.WHITE);

        // Back to login button
        backToLoginButton = createStyledButton("Already have an account? Login", new Color(255, 255, 255), new Color(91, 134, 229));
        backToLoginButton.setBorder(BorderFactory.createLineBorder(new Color(91, 134, 229), 2));
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 15, getHeight() - 10);
                    g2.dispose();
                }
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(350, 50));

        // Add focus effects
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(91, 134, 229), 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });

        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 15, getHeight() - 10);
                    g2.dispose();
                }
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(350, 50));

        // Add focus effects
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(91, 134, 229), 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });

        return field;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        comboBox.setPreferredSize(new Dimension(350, 50));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Custom renderer for better appearance
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                if (isSelected) {
                    setBackground(new Color(91, 134, 229));
                    setForeground(Color.WHITE);
                }
                return this;
            }
        });

        return comboBox;
    }

    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(textColor);
        button.setPreferredSize(new Dimension(350, 50));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void setupLayout() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);

        // Create registration form panel
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new GridBagLayout());

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Join our inventory management system");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1; gbc.insets = new Insets(0, 15, 25, 15);
        formPanel.add(subtitleLabel, gbc);

        // Username
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.insets = new Insets(8, 15, 8, 15);
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridy = 3;
        formPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridy = 4;
        formPanel.add(confirmPasswordField, gbc);

        // Role Label
        JLabel roleLabel = new JLabel("Select Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        roleLabel.setForeground(Color.WHITE);
        gbc.gridy = 5; gbc.insets = new Insets(15, 15, 5, 15);
        formPanel.add(roleLabel, gbc);

        // Role ComboBox
        gbc.gridy = 6; gbc.insets = new Insets(0, 15, 8, 15);
        formPanel.add(roleComboBox, gbc);

        // Register button
        gbc.gridy = 7; gbc.insets = new Insets(20, 15, 12, 15);
        formPanel.add(registerButton, gbc);

        // Back to login button
        gbc.gridy = 8; gbc.insets = new Insets(8, 15, 15, 15);
        formPanel.add(backToLoginButton, gbc);

        // Add form panel to main panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainPanel.add(formPanel, mainGbc);
    }

    private void addEventListeners() {
        // Enter key support
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performRegistration();
                }
            }
        };
        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        confirmPasswordField.addKeyListener(enterKeyListener);

        registerButton.addActionListener(e -> performRegistration());

        backToLoginButton.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        // Hover effects for buttons
        addHoverEffect(registerButton);
        addHoverEffect(backToLoginButton);

        // Real-time password validation
        confirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                validatePasswordMatch();
            }
        });
    }

    private void addHoverEffect(JButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });
    }

    private void validatePasswordMatch() {
        String password = String.valueOf(passwordField.getPassword());
        String confirmPassword = String.valueOf(confirmPasswordField.getPassword());

        if (!confirmPassword.isEmpty()) {
            if (password.equals(confirmPassword)) {
                confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GREEN, 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            } else {
                confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.RED, 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        }
    }

    private void performRegistration() {
        String username = usernameField.getText().trim();
        String password = String.valueOf(passwordField.getPassword());
        String confirmPassword = String.valueOf(confirmPasswordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        // Validation
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showStyledMessage("Please fill all fields", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 3) {
            showStyledMessage("Username must be at least 3 characters long", "Warning", JOptionPane.WARNING_MESSAGE);
            usernameField.requestFocus();
            return;
        }

        if (password.length() < 6) {
            showStyledMessage("Password must be at least 6 characters long", "Warning", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            showStyledMessage("Passwords do not match", "Warning", JOptionPane.WARNING_MESSAGE);
            confirmPasswordField.requestFocus();
            return;
        }

        // Add loading state
        registerButton.setText("Creating Account...");
        registerButton.setEnabled(false);

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                try (Connection conn = DBConnection.getConnection()) {  // ← USING DBConnection HERE
                    // Check if username already exists
                    String checkSql = "SELECT * FROM users WHERE username = ?";
                    PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                    checkStmt.setString(1, username);
                    ResultSet rs = checkStmt.executeQuery();

                    if (rs.next()) {
                        return "exists";
                    }

                    // Insert new user - THIS IS WHERE DATA IS STORED
                    String insertSql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(insertSql);
                    stmt.setString(1, username);
                    stmt.setString(2, hashPassword(password));  // ← Password is hashed
                    stmt.setString(3, role);
                    stmt.executeUpdate();  // ← DATA GETS SAVED TO DATABASE HERE

                    return "success";
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return "error";
                }
            }
        };
        worker.execute();
    }

    private void showStyledMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password; // fallback (not secure)
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new RegistrationPage());
    }
}
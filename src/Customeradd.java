import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.regex.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Customeradd extends JFrame {
    
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/store_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    // Modern color palette
    private final Color PRIMARY_COLOR = new Color(67, 97, 238); // Vibrant blue
    private final Color SECONDARY_COLOR = new Color(134, 168, 231); // Lighter blue
    private final Color BACKGROUND_COLOR = new Color(248, 249, 252); // Light gray-blue
    private final Color TEXT_COLOR = new Color(51, 51, 51);
    private final Color ERROR_COLOR = new Color(255, 71, 87); // Coral red
    private final Color SUCCESS_COLOR = new Color(46, 213, 115); // Green
    private final Color WARNING_COLOR = new Color(255, 165, 2); // Orange
    
    private JTextField firstNameField, lastNameField, emailField, phoneField;
    private JComboBox<String> genderCombo;
    private JTextArea addressArea;
    private JButton submitBtn, resetBtn, closeBtn;
    private JLabel formTitle;
    
    private Connection connection;
    
    public Customeradd() {
        initializeDatabase();
        createUI();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createCustomerTable();
        } catch (ClassNotFoundException e) {
            showErrorDialog("MySQL JDBC Driver not found!", "Database Error");
            System.exit(1);
        } catch (SQLException e) {
            showErrorDialog("Failed to connect to database: " + e.getMessage(), "Database Error");
            System.exit(1);
        }
    }
    
    private void createCustomerTable() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS customers ("
                + "customer_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "first_name VARCHAR(50) NOT NULL, "
                + "last_name VARCHAR(50) NOT NULL, "
                + "email VARCHAR(100) UNIQUE, "
                + "phone VARCHAR(20) NOT NULL, "
                + "gender VARCHAR(10), "
                + "address TEXT, "
                + "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
        
        try (Statement statement = connection.createStatement()) {
            statement.execute(createTableSQL);
        }
    }
    
    private void createCustomerPersonalTable(String firstName, String lastName) throws SQLException {
        String tableName = firstName.toLowerCase() + "_" + lastName.toLowerCase();
        
        // Sanitize table name to prevent SQL injection
        if (!tableName.matches("[a-z_]+")) {
            throw new SQLException("Invalid table name");
        }
        
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName + " ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "date VARCHAR(20) NOT NULL,"
                    + "style VARCHAR(50) NOT NULL,"
                    + "sleeve VARCHAR(20) NOT NULL,"
                    + "remarks TEXT,"
                    + "cartoon_number VARCHAR(50),"
                    + "lot_number VARCHAR(50),"
                    + "branch VARCHAR(10) NOT NULL,"
                    + "customer VARCHAR(100),"
                    + "size_s INT DEFAULT 0,"
                    + "size_m INT DEFAULT 0,"
                    + "size_l INT DEFAULT 0,"
                    + "size_xl INT DEFAULT 0,"
                    + "size_xxl INT DEFAULT 0,"
                    + "total INT DEFAULT 0,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")";
        
        try (Statement statement = connection.createStatement()) {
            statement.execute(createTableSQL);
        }
    }
    
    private void createUI() {
        setTitle("Customer Registration");
        setSize(900, 700);
        
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
        
        // Main panel with modern design
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background with subtle gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(245, 247, 250), getWidth(), getHeight(), Color.WHITE);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Draw accent at top
                g2d.setColor(PRIMARY_COLOR);
                g2d.fillRect(0, 0, getWidth(), 5);
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header panel with shadow effect
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        formTitle = new JLabel("CUSTOMER REGISTRATION", JLabel.CENTER);
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        formTitle.setForeground(new Color(60, 60, 60));
        headerPanel.add(formTitle, BorderLayout.CENTER);
        
        // Modern close button
        closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        closeBtn.setForeground(new Color(0, 0, 0));
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeBtn.setForeground(ERROR_COLOR);
            }
            public void mouseExited(MouseEvent e) {
                closeBtn.setForeground(new Color(120, 120, 120));
            }
        });
        closeBtn.addActionListener(e -> {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
           this.dispose();
        });
        headerPanel.add(closeBtn, BorderLayout.EAST);
        
        // Form panel with card-like appearance
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setOpaque(false);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(PRIMARY_COLOR, 1, 15),
            new EmptyBorder(30, 40, 30, 40)
        ));
        
        // Form fields panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // First Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createModernLabel("First Name *"), gbc);
        
        gbc.gridx = 1;
        firstNameField = createModernTextField();
        formPanel.add(firstNameField, gbc);
        
        // Last Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createModernLabel("Last Name *"), gbc);
        
        gbc.gridx = 1;
        lastNameField = createModernTextField();
        formPanel.add(lastNameField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createModernLabel("Email *"), gbc);
        
        gbc.gridx = 1;
        emailField = createModernTextField();
        formPanel.add(emailField, gbc);
        
        // Phone
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createModernLabel("Phone *"), gbc);
        
        gbc.gridx = 1;
        phoneField = createModernTextField();
        formPanel.add(phoneField, gbc);
        
        // Gender
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createModernLabel("Gender *"), gbc);
        
        gbc.gridx = 1;
        genderCombo = new JComboBox<>(new String[]{"Select Gender", "Male", "Female", "Other"});
        styleModernComboBox(genderCombo);
        formPanel.add(genderCombo, gbc);
        
        // Address
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createModernLabel("Address"), gbc);
        
        gbc.gridx = 1;
        addressArea = new JTextArea(4, 20);
        styleModernTextArea(addressArea);
        JScrollPane scrollPane = new JScrollPane(addressArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        formPanel.add(scrollPane, gbc);
        
        formCard.add(formPanel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        submitBtn = createModernButton("REGISTER", PRIMARY_COLOR, new Color(56, 83, 200));
        submitBtn.addActionListener(this::submitForm);
        
        resetBtn = createModernButton("RESET", new Color(120, 120, 120), new Color(90, 90, 90));
        resetBtn.addActionListener(e -> resetForm());
        
        buttonPanel.add(submitBtn);
        buttonPanel.add(resetBtn);
        
        formCard.add(buttonPanel);
        
        // Add components to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formCard, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Add modern window dragging
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                getContentPane().setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }
            public void mouseReleased(MouseEvent e) {
                getContentPane().setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter() {
            private int x, y;
            public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - x, getLocation().y + e.getY() - y);
            }
            public void mouseMoved(MouseEvent e) {
                x = e.getX();
                y = e.getY();
            }
        });
    }
    
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }
    
    private JTextField createModernTextField() {
        JTextField field = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!isOpaque()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Paint background
                    g2d.setColor(getBackground());
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    
                    // Paint border
                    if (getBorder() != null) {
                        g2d.setColor(((Customeradd.RoundBorder) getBorder()).getBorderColor(this));
                        g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                    }
                    
                    g2d.dispose();
                }
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBackground(Color.WHITE);
        field.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
        field.setOpaque(false);
        field.setMargin(new Insets(10, 12, 10, 12));
        
        // Add focus effect
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(new RoundBorder(PRIMARY_COLOR, 2, 8));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
            }
        });
        
        return field;
    }
    
    private void styleModernComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(TEXT_COLOR);
        combo.setBackground(Color.WHITE);
        combo.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? PRIMARY_COLOR : Color.WHITE);
                setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        
        // Add focus effect
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                combo.setBorder(new RoundBorder(PRIMARY_COLOR, 2, 8));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                combo.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
            }
        });
    }
    
    private void styleModernTextArea(JTextArea area) {
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setForeground(TEXT_COLOR);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
    }
    
    private JButton createModernButton(String text, Color topColor, Color bottomColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Paint gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, getModel().isPressed() ? bottomColor : topColor,
                    0, getHeight(), getModel().isPressed() ? topColor : bottomColor
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Paint text
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(12, 30, 12, 30));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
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
        
        return button;
    }
    
    private void submitForm(ActionEvent e) {
        if (validateForm()) {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String gender = (String) genderCombo.getSelectedItem();
            String address = addressArea.getText().trim();
            
            String insertSQL = "INSERT INTO customers (first_name, last_name, email, phone, gender, address) " +
                              "VALUES (?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement pstmt = connection.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, firstName);
                pstmt.setString(2, lastName);
                pstmt.setString(3, email);
                pstmt.setString(4, phone);
                pstmt.setString(5, gender.equals("Select Gender") ? null : gender);
                pstmt.setString(6, address.isEmpty() ? null : address);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Get the generated customer ID
                    ResultSet rs = pstmt.getGeneratedKeys();
                    int customerId = -1;
                    if (rs.next()) {
                        customerId = rs.getInt(1);
                    }
                    
                    // Create personal table for the customer
                    createCustomerPersonalTable(firstName, lastName);
                    
                    showSuccessDialog("Customer registered successfully!\n" +
                                     "Personal purchase table created: " + 
                                     firstName.toLowerCase() + "_" + lastName.toLowerCase(), 
                                     "Registration Complete");
                    resetForm();
                } else {
                    showErrorDialog("Failed to register customer", "Registration Error");
                }
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                    showWarningDialog("Email already exists in the system", "Duplicate Entry");
                } else {
                    showErrorDialog("Database error: " + ex.getMessage(), "Database Error");
                }
            }
        }
    }
    
    private boolean validateForm() {
        boolean isValid = true;
        
        // Validate First Name
        if (firstNameField.getText().trim().isEmpty()) {
            showError(firstNameField, "First name is required");
            isValid = false;
        } else if (!firstNameField.getText().trim().matches("[a-zA-Z]+")) {
            showError(firstNameField, "First name should contain only letters");
            isValid = false;
        } else {
            clearError(firstNameField);
        }
        
        // Validate Last Name
        if (lastNameField.getText().trim().isEmpty()) {
            showError(lastNameField, "Last name is required");
            isValid = false;
        } else if (!lastNameField.getText().trim().matches("[a-zA-Z]+")) {
            showError(lastNameField, "Last name should contain only letters");
            isValid = false;
        } else {
            clearError(lastNameField);
        }
        
        // Validate Email
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            showError(emailField, "Email is required");
            isValid = false;
        } else if (!isValidEmail(email)) {
            showError(emailField, "Invalid email format");
            isValid = false;
        } else {
            clearError(emailField);
        }
        
        // Validate Phone
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showError(phoneField, "Phone number is required");
            isValid = false;
        } else if (!isValidPhone(phone)) {
            showError(phoneField, "Invalid phone number (10+ digits)");
            isValid = false;
        } else {
            clearError(phoneField);
        }
        
        // Validate Gender
        if (genderCombo.getSelectedIndex() == 0) {
            showWarningDialog("Please select a gender", "Validation Error");
            isValid = false;
        }
        
        return isValid;
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10,}");
    }
    
    private void showError(JComponent component, String message) {
        if (component instanceof JTextField) {
            component.setBorder(new RoundBorder(ERROR_COLOR, 2, 8));
        } else if (component instanceof JComboBox) {
            component.setBorder(new RoundBorder(ERROR_COLOR, 2, 8));
        }
        component.setToolTipText(message);
    }
    
    private void clearError(JComponent component) {
        if (component instanceof JTextField) {
            component.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
        } else if (component instanceof JComboBox) {
            component.setBorder(new RoundBorder(new Color(200, 200, 200), 1, 8));
        }
        component.setToolTipText(null);
    }
    
    private void resetForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        genderCombo.setSelectedIndex(0);
        addressArea.setText("");
        
        clearError(firstNameField);
        clearError(lastNameField);
        clearError(emailField);
        clearError(phoneField);
    }
    
    private void showErrorDialog(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    private void showWarningDialog(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }
    
    private void showSuccessDialog(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set modern look and feel
                UIManager.setLookAndFeel("com.jtattoo.plaf.graphite.GraphiteLookAndFeel");
                
                // Create and show the form
                Customeradd form = new Customeradd();
                form.setVisible(true);
            } catch (Exception e) {
                try {
                    // Fallback to system LAF if custom LAF not available
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    Customeradd form = new Customeradd();
                    form.setVisible(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }
    
    // Custom rounded border class
    private static class RoundBorder implements javax.swing.border.Border {
        private Color color;
        private int thickness;
        private int radius;
        
        public RoundBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }
        
        public Color getBorderColor(Component c) {
            return color;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            g2d.drawRoundRect(x, y, width-1, height-1, radius, radius);
            g2d.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }
        
        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
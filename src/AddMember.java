import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

public class AddMember extends JFrame {
    private ArrayList<User> users = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable userTable;
    private TableRowSorter<DefaultTableModel> sorter;
    
    // Database connection variables
    private Connection connection;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/store_management";
    private static final String DB_USER = "root"; // Change as per your setup
    private static final String DB_PASSWORD = ""; // Change as per your setup
    
    // Form fields
    private JTextField nameField, usernameField, emailField, phoneField, searchField;
    private JPasswordField passwordField;
    private JButton saveButton, clearButton, deleteButton;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(0, 120, 215);
    private final Color SECONDARY_COLOR = new Color(240, 240, 240);
    private final Color SAVE_COLOR = new Color(46, 125, 50);    // Green
private final Color CLEAR_COLOR = new Color(158, 158, 158); // Gray
private final Color DELETE_COLOR = new Color(198, 40, 40);  // Red
private final Color REFRESH_COLOR = new Color(2, 119, 189); // Blue
    private JButton refreshButton;
    
    public AddMember() {
        setTitle("Add Member - Man Allen Garment (Pvt) Ltd");
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(700, 100));
        
        // Initialize database connection
        initializeDatabase();
        
        initUI();
        pack();
        setLocationRelativeTo(null);
    }
    
    private void initializeDatabase() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            // Create users table if it doesn't exist
            String createTableSQL = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100), " +
                "phone VARCHAR(20), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)";
            
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createTableSQL);
            }
            
            // Load existing users from database
            loadUsersFromDatabase();
            
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, 
                "MySQL JDBC Driver not found!", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection error: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void loadUsersFromDatabase() {
        users.clear();
        String query = "SELECT name, username, password, email, phone FROM users";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                User user = new User(
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("email"),
                    rs.getString("phone")
                );
                users.add(user);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading users: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initUI() {
        // Main container with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Create form panel
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.NORTH);
        
        // Create table and search panel
        JPanel tablePanel = createTablePanel();
        mainPanel.add(new JScrollPane(tablePanel), BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("User Information"));
        panel.setBackground(Color.WHITE);
        
        // Form fields with GridBagLayout for precise control
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0: Name
        gbc.gridx = 0; gbc.gridy = 0;
        fieldsPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        nameField = new JTextField(20);
        fieldsPanel.add(nameField, gbc);
        
        // Row 1: Username
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        fieldsPanel.add(usernameField, gbc);
        
        // Row 2: Password
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        fieldsPanel.add(passwordField, gbc);
        
        // Row 3: Email
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        emailField = new JTextField(20);
        fieldsPanel.add(emailField, gbc);
        
        // Row 4: Phone
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        phoneField = new JTextField(20);
        fieldsPanel.add(phoneField, gbc);
        
        panel.add(fieldsPanel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
saveButton = createEnhancedButton("Save", SAVE_COLOR);
clearButton = createEnhancedButton("Clear", CLEAR_COLOR);
deleteButton = createEnhancedButton("Delete", DELETE_COLOR);
refreshButton = createEnhancedButton("Refresh", REFRESH_COLOR);
        
        saveButton.addActionListener(this::saveUser);
        clearButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(this::deleteUser);
        
        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(deleteButton);
        
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("User List"));
        panel.setBackground(SECONDARY_COLOR);
        
        // Create table model
        String[] columns = {"Name", "Username", "Email", "Phone", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Only action column is editable
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setRowHeight(30);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setReorderingAllowed(false);
        
        // Add sorter for the table
        sorter = new TableRowSorter<>(tableModel);
        userTable.setRowSorter(sorter);
        
        // Custom renderer for the action column
        userTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(SECONDARY_COLOR);
        searchPanel.setBorder(new EmptyBorder(5, 0, 10, 0));
        
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 30));
        searchField.putClientProperty("JTextField.placeholderText", "Search users...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable(searchField.getText());
            }
        });
        
        JButton refreshButton = createEnhancedButton("Refresh", REFRESH_COLOR);
        refreshButton.addActionListener(e -> refreshTable());
        
        JPanel searchControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchControlPanel.setBackground(SECONDARY_COLOR);
        searchControlPanel.add(new JLabel("Search:"));
        searchControlPanel.add(searchField);
        searchControlPanel.add(refreshButton);
        
        searchPanel.add(searchControlPanel, BorderLayout.WEST);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        
        // Load data into table
        refreshTable();
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
   private JButton createEnhancedButton(String text, Color bgColor) {
    JButton button = new JButton(text.toUpperCase());
    
    // Make button always visible with strong contrast
    button.setBackground(bgColor);
    button.setForeground(Color.BLACK);  // Changed from Color.WHITE to Color.BLACK
    button.setFont(new Font("SansSerif", Font.BOLD, 12));
    
    // Add prominent border and padding
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 2),  // Thicker border
        BorderFactory.createEmptyBorder(10, 20, 10, 20)      // More padding
    ));
    
    // Remove focus paint but keep it accessible
    button.setFocusPainted(false);
    button.setFocusable(true);
    
    // Cursor indication
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    
    // Add subtle hover effect without making button disappear
    // Add subtle hover effect without making button disappear
button.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseEntered(MouseEvent e) {
        button.setBackground(bgColor.brighter());
        button.setForeground(Color.BLACK);  // Ensure text stays black
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
    }
    
    @Override
    public void mouseExited(MouseEvent e) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);  // Ensure text stays black
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
    }
});

// Add pressed effect
button.addMouseListener(new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent e) {
        button.setBackground(bgColor.darker());
        button.setForeground(Color.BLACK);  // Ensure text stays black
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
        button.setBackground(bgColor.brighter());
        button.setForeground(Color.BLACK);  // Ensure text stays black
    }
});
    
    // Add pressed effect
    button.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            button.setBackground(bgColor.darker());
        }
        
        @Override
        public void mouseReleased(MouseEvent e) {
            button.setBackground(bgColor.brighter());
        }
    });
    
    return button;
}

    
    private void saveUser(ActionEvent e) {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        
        // Validation
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Name, Username, and Password are required fields.", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!email.isEmpty() && !email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid email address.", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create or update user
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            // Add new user to database
            if (saveUserToDatabase(name, username, password, email, phone)) {
                // Add to local list and table if database save was successful
                User user = new User(name, username, password, email, phone);
                users.add(user);
                addUserToTable(user);
            }
        } else {
            // Update existing user in database
            int modelRow = userTable.convertRowIndexToModel(selectedRow);
            User user = users.get(modelRow);
            String oldUsername = user.getUsername();
            
            if (updateUserInDatabase(oldUsername, name, username, password, email, phone)) {
                // Update local user and table if database update was successful
                user.setName(name);
                user.setUsername(username);
                user.setPassword(password);
                user.setEmail(email);
                user.setPhone(phone);
                tableModel.setValueAt(name, modelRow, 0);
                tableModel.setValueAt(username, modelRow, 1);
                tableModel.setValueAt(email, modelRow, 2);
                tableModel.setValueAt(phone, modelRow, 3);
            }
        }
        
        clearForm();
    }
    
    private boolean saveUserToDatabase(String name, String username, String password, String email, String phone) {
        String sql = "INSERT INTO users (name, username, password, email, phone) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "User saved successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            return true;
            
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry for unique column
                JOptionPane.showMessageDialog(this, 
                    "Username already exists!", 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error saving user: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }
    
    private boolean updateUserInDatabase(String oldUsername, String name, String username, 
                                       String password, String email, String phone) {
        String sql = "UPDATE users SET name = ?, username = ?, password = ?, email = ?, phone = ? " +
                     "WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, oldUsername);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, 
                    "User updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(this, 
                    "User not found in database!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry for unique column
                JOptionPane.showMessageDialog(this, 
                    "Username already exists!", 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error updating user: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }
    
    private void deleteUser(ActionEvent e) {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a user to delete.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this user?", 
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = userTable.convertRowIndexToModel(selectedRow);
            User user = users.get(modelRow);
            
            if (deleteUserFromDatabase(user.getUsername())) {
                users.remove(modelRow);
                tableModel.removeRow(modelRow);
                clearForm();
            }
        }
    }
    
    private boolean deleteUserFromDatabase(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, 
                    "User deleted successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(this, 
                    "User not found in database!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error deleting user: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void clearForm() {
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        emailField.setText("");
        phoneField.setText("");
        userTable.clearSelection();
    }
    
    private void addUserToTable(User user) {
        Object[] rowData = {
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getPhone(),
            "Edit/Delete"
        };
        tableModel.addRow(rowData);
    }
    
    private void refreshTable() {
        // Reload data from database
        loadUsersFromDatabase();
        
        // Refresh table
        tableModel.setRowCount(0);
        for (User user : users) {
            addUserToTable(user);
        }
        searchField.setText("");
    }
    
    private void filterTable(String query) {
        if (query.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }
    
    // Button renderer and editor for action column
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private String label;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            JButton button = new JButton(label);
            button.addActionListener(e -> {
                int modelRow = table.convertRowIndexToModel(row);
                User user = users.get(modelRow);
                
                // Populate form with selected user's data
                nameField.setText(user.getName());
                usernameField.setText(user.getUsername());
                passwordField.setText(user.getPassword());
                emailField.setText(user.getEmail());
                phoneField.setText(user.getPhone());
                
                // Select the row in the table
                table.setRowSelectionInterval(row, row);
                
                // Close the editor
                fireEditingStopped();
            });
            return button;
        }
        
        public Object getCellEditorValue() {
            return label;
        }
    }
    
    @Override
    public void dispose() {
        // Close database connection when window is closed
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        super.dispose();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            AddMember form = new AddMember();
            form.setVisible(true);
        });
    }
}

class User {
    private String name;
    private String username;
    private String password;
    private String email;
    private String phone;

    public User(String name, String username, String password, String email, String phone) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
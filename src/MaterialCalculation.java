import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MaterialCalculation extends JFrame {
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/store_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Change to your password
    
    // Form fields
    private JTextField dateField;
    private JTextField lotNoField;
    private JTextField cutNoField;
    private JTextField lengthField;
    private JTextField widthField;
    private JTextField consumePerUnitField;
    private JTextField cutQuantityField;
    private JTextField totalMaterialField;
    private JTextField balanceField;
    private JTable dataTable;
    private MaterialTableModel tableModel;
    private Connection connection;

    public MaterialCalculation() {
        setTitle("Material Balance Calculator");
       
        // Set window to maximize initially
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        // Initialize database connection
        initializeDatabase();

        // Create main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        add(mainPanel);

        // Create form panel
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.NORTH);

        // Create table
        tableModel = new MaterialTableModel();
        dataTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(dataTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Material Records"));
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Load existing data
        loadMaterialData();

        // Add some styling
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        setVisible(true);
    }

    private void initializeDatabase() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            // Create tables if they don't exist
            createTables();
            
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, 
                "MySQL JDBC Driver not found!", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to connect to database: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void createTables() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS materials (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "date VARCHAR(10) NOT NULL, " +
            "lot_no VARCHAR(50) NOT NULL, " +
            "cut_no VARCHAR(50) NOT NULL, " +
            "length DOUBLE NOT NULL, " +
            "width DOUBLE, " +
            "consume_per_unit DOUBLE NOT NULL, " +
            "cut_quantity INT NOT NULL, " +
            "total_material DOUBLE NOT NULL, " +
            "balance DOUBLE NOT NULL" +
            ")";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    private void loadMaterialData() {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM materials ORDER BY date DESC")) {
            
            tableModel.clearRecords();
            
            while (rs.next()) {
                MaterialRecord record = new MaterialRecord(
                    rs.getString("date"),
                    rs.getString("lot_no"),
                    rs.getString("cut_no"),
                    rs.getDouble("length"),
                    rs.getDouble("width"),
                    rs.getDouble("consume_per_unit"),
                    rs.getInt("cut_quantity"),
                    rs.getDouble("total_material"),
                    rs.getDouble("balance")
                );
                tableModel.addRecord(record);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading data: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Material Data Entry"));

        // Date field with manual input
        formPanel.add(createStyledLabel("Date* (YYYY-MM-DD):"));
        dateField = createStyledTextField();
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        formPanel.add(dateField);

        // Lot No
        formPanel.add(createStyledLabel("Lot No*:"));
        lotNoField = createStyledTextField();
        formPanel.add(lotNoField);

        // Cut No
        formPanel.add(createStyledLabel("Cut No*:"));
        cutNoField = createStyledTextField();
        formPanel.add(cutNoField);

        // Length
        formPanel.add(createStyledLabel("Length (m)*:"));
        lengthField = createStyledTextField();
        formPanel.add(lengthField);

        // Width
        formPanel.add(createStyledLabel("Width (m):"));
        widthField = createStyledTextField();
        formPanel.add(widthField);

        // Consume per unit
        formPanel.add(createStyledLabel("Consume per unit*:"));
        consumePerUnitField = createStyledTextField();
        formPanel.add(consumePerUnitField);

        // Cut Quantity
        formPanel.add(createStyledLabel("Cut Quantity*:"));
        cutQuantityField = createStyledTextField();
        formPanel.add(cutQuantityField);

        // Total Material (calculated)
        formPanel.add(createStyledLabel("Total Material (m):"));
        totalMaterialField = createStyledTextField();
        totalMaterialField.setEditable(false);
        totalMaterialField.setBackground(new Color(240, 240, 240));
        formPanel.add(totalMaterialField);

        // Balance (calculated)
        formPanel.add(createStyledLabel("Balance:"));
        balanceField = createStyledTextField();
        balanceField.setEditable(false);
        balanceField.setBackground(new Color(240, 240, 240));
        formPanel.add(balanceField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        JButton calculateBtn = createStyledButton("Calculate", new Color(70, 130, 180));
        calculateBtn.addActionListener(this::calculateAction);
        buttonPanel.add(calculateBtn);

        JButton saveBtn = createStyledButton("Save", new Color(34, 139, 34));
        saveBtn.addActionListener(this::saveAction);
        buttonPanel.add(saveBtn);

        JButton clearBtn = createStyledButton("Clear", new Color(220, 53, 69));
        clearBtn.addActionListener(this::clearAction);
        buttonPanel.add(clearBtn);

        JButton refreshBtn = createStyledButton("Refresh", new Color(255, 165, 0));
        refreshBtn.addActionListener(e -> loadMaterialData());
        buttonPanel.add(refreshBtn);

        formPanel.add(new JLabel()); // empty cell for layout
        formPanel.add(buttonPanel);

        return formPanel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK); // Changed to black text
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return button;
    }

    private void calculateAction(ActionEvent e) {
        try {
            // First validate date format
            if (!isValidDate(dateField.getText())) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter date in YYYY-MM-DD format",
                    "Invalid Date Format",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            double length = Double.parseDouble(lengthField.getText());
            double consumePerUnit = Double.parseDouble(consumePerUnitField.getText());
            int cutQuantity = Integer.parseInt(cutQuantityField.getText());
            
            // Calculate Total Material = consume per unit * cut quantity
            double totalMaterial = consumePerUnit * cutQuantity;
            totalMaterialField.setText(String.format("%.2f", totalMaterial));
            
            // Calculate Balance = length - total material
            double balance = length - totalMaterial;
            balanceField.setText(String.format("%.2f", balance));
            
            // Show appropriate message based on balance
            if (balance < 0) {
                double shortage = Math.abs(balance);
                JOptionPane.showMessageDialog(this, 
                    String.format("WARNING: Material SHORTAGE of %.2f meters", shortage),
                    "Shortage Alert",
                    JOptionPane.WARNING_MESSAGE);
                balanceField.setBackground(new Color(255, 200, 200)); // Light red
            } else {
                JOptionPane.showMessageDialog(this, 
                    String.format("Material EXCESS of %.2f meters", balance),
                    "Excess Information",
                    JOptionPane.INFORMATION_MESSAGE);
                balanceField.setBackground(new Color(200, 255, 200)); // Light green
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers in all required fields:\n" +
                "- Length must be a number\n" +
                "- Consume per unit must be a number\n" +
                "- Cut Quantity must be a whole number", 
                "Calculation Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            sdf.parse(dateStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveAction(ActionEvent e) {
        if (validateFields()) {
            try {
                // Validate date format
                if (!isValidDate(dateField.getText())) {
                    JOptionPane.showMessageDialog(this, 
                        "Please enter date in YYYY-MM-DD format",
                        "Invalid Date Format",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Parse all values
                double length = Double.parseDouble(lengthField.getText());
                double width = widthField.getText().isEmpty() ? 0 : Double.parseDouble(widthField.getText());
                double consumePerUnit = Double.parseDouble(consumePerUnitField.getText());
                int cutQuantity = Integer.parseInt(cutQuantityField.getText());
                double totalMaterial = consumePerUnit * cutQuantity;
                double balance = length - totalMaterial;
                
                // Insert into database
                String insertSQL = "INSERT INTO materials (date, lot_no, cut_no, length, width, " +
                                 "consume_per_unit, cut_quantity, total_material, balance) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)) {
                    pstmt.setString(1, dateField.getText());
                    pstmt.setString(2, lotNoField.getText());
                    pstmt.setString(3, cutNoField.getText());
                    pstmt.setDouble(4, length);
                    pstmt.setDouble(5, width);
                    pstmt.setDouble(6, consumePerUnit);
                    pstmt.setInt(7, cutQuantity);
                    pstmt.setDouble(8, totalMaterial);
                    pstmt.setDouble(9, balance);
                    
                    pstmt.executeUpdate();
                    
                    // Show success message
                    JOptionPane.showMessageDialog(this, 
                        "Record saved successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Clear form and reload data
                    clearForm();
                    loadMaterialData();
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid numeric values detected", 
                    "Save Error", 
                    JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Database error: " + ex.getMessage(), 
                    "Save Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateFields() {
        // Check required fields
        if (dateField.getText().trim().isEmpty()) {
            showValidationError("Please enter Date");
            dateField.requestFocus();
            return false;
        }
        
        if (lotNoField.getText().trim().isEmpty()) {
            showValidationError("Please enter Lot No");
            lotNoField.requestFocus();
            return false;
        }
        
        if (cutNoField.getText().trim().isEmpty()) {
            showValidationError("Please enter Cut No");
            cutNoField.requestFocus();
            return false;
        }
        
        if (lengthField.getText().trim().isEmpty()) {
            showValidationError("Please enter Length");
            lengthField.requestFocus();
            return false;
        }
        
        if (consumePerUnitField.getText().trim().isEmpty()) {
            showValidationError("Please enter Consume per unit");
            consumePerUnitField.requestFocus();
            return false;
        }
        
        if (cutQuantityField.getText().trim().isEmpty()) {
            showValidationError("Please enter Cut Quantity");
            cutQuantityField.requestFocus();
            return false;
        }
        
        // Validate numeric fields
        try {
            Double.parseDouble(lengthField.getText());
            if (!widthField.getText().isEmpty()) {
                Double.parseDouble(widthField.getText());
            }
            Double.parseDouble(consumePerUnitField.getText());
            Integer.parseInt(cutQuantityField.getText());
        } catch (NumberFormatException e) {
            showValidationError("Please enter valid numbers in numeric fields");
            return false;
        }
        
        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, 
            message, 
            "Validation Error", 
            JOptionPane.WARNING_MESSAGE);
    }

    private void clearAction(ActionEvent e) {
        clearForm();
    }

    private void clearForm() {
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        lotNoField.setText("");
        cutNoField.setText("");
        lengthField.setText("");
        widthField.setText("");
        consumePerUnitField.setText("");
        cutQuantityField.setText("");
        totalMaterialField.setText("");
        balanceField.setText("");
        balanceField.setBackground(new Color(240, 240, 240));
        lotNoField.requestFocus();
    }

    @Override
    public void dispose() {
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
            new MaterialCalculation();
        });
    }
}

class MaterialTableModel extends javax.swing.table.AbstractTableModel {
    private java.util.List<MaterialRecord> records = new java.util.ArrayList<>();
    private String[] columnNames = {"Date", "Lot No", "Cut No", "Length", "Width", 
                                   "Consume", "Quantity", "Total Material", "Balance"};

    public void addRecord(MaterialRecord record) {
        records.add(record);
        fireTableRowsInserted(records.size()-1, records.size()-1);
    }

    public void clearRecords() {
        records.clear();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return records.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        MaterialRecord record = records.get(rowIndex);
        switch (columnIndex) {
            case 0: return record.date();
            case 1: return record.lotNo();
            case 2: return record.cutNo();
            case 3: return String.format("%.2f", record.length());
            case 4: return record.width() == 0 ? "-" : String.format("%.2f", record.width());
            case 5: return String.format("%.2f", record.consumePerUnit());
            case 6: return record.cutQuantity();
            case 7: return String.format("%.2f", record.totalMaterial());
            case 8: return String.format("%.2f", record.balance());
            default: return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 6 ? Integer.class : String.class;
    }
}

record MaterialRecord(
    String date, 
    String lotNo, 
    String cutNo, 
    double length, 
    double width, 
    double consumePerUnit, 
    int cutQuantity, 
    double totalMaterial, 
    double balance
) {}
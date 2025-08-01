import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Label extends JFrame {
    // Database connection variables
    private static final String DB_URL = "jdbc:mysql://localhost:3306/store_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SECONDARY_COLOR = new Color(240, 240, 240);
    private final Color ACCENT_COLOR = new Color(255, 153, 0);

    // Components
    private JTextField dateField, cartoonNumberField, lotNoField;
    private JComboBox<String> styleComboBox, sleeveComboBox, branchComboBox, customerComboBox;
    private JTextArea remarksArea;
    private JTextField[] sizeFields;
    private JLabel totalLabel;
    private JTextArea previewArea;
    private JButton printButton, saveDBButton, clearButton, exportButton;
    private Connection connection;
    private JTable recordsTable;
    private JTabbedPane tabbedPane;
    private boolean componentsInitialized = false;

    public Label() {
        setTitle(" Label Printer");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        // Initialize database connection
        initializeDatabase();
        
        // Create main panel with tabbed interface
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Label Creator", createInputPanel());
        tabbedPane.addTab("Preview", createPreviewPanel());
        tabbedPane.addTab("View Records", createRecordsPanel());
        
        add(tabbedPane);
        
        // Mark components as initialized
        componentsInitialized = true;
        
        // Initial update
        updatePreview();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            // Create garment_labels table if not exists
            String createLabelTableSQL = "CREATE TABLE IF NOT EXISTS garment_labels ("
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
            
            // Create customers table if not exists (with first_name and last_name)
            String createCustomerTableSQL = "CREATE TABLE IF NOT EXISTS customers ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "first_name VARCHAR(50) NOT NULL,"
                    + "last_name VARCHAR(50) NOT NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")";
            
            // Create nipun_pradeep table if not exists
            String createNipunPradeepTableSQL = "CREATE TABLE IF NOT EXISTS nipun_pradeep ("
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
            
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createLabelTableSQL);
                stmt.execute(createCustomerTableSQL);
                stmt.execute(createNipunPradeepTableSQL);
            }
            
        } catch (ClassNotFoundException e) {
            showErrorDialog("MySQL JDBC Driver not found!", "Database Error");
            System.exit(1);
        } catch (SQLException e) {
            showErrorDialog("Database connection failed: " + e.getMessage(), "Database Error");
            System.exit(1);
        }
    }
    
    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);
        
        RecordsTableModel tableModel = new RecordsTableModel();
        recordsTable = new JTable(tableModel);
        recordsTable.setFillsViewportHeight(true);
        recordsTable.setAutoCreateRowSorter(true);
        
        JScrollPane scrollPane = new JScrollPane(recordsTable);
        scrollPane.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(PRIMARY_COLOR, 2), "Records", 
                TitledBorder.CENTER, TitledBorder.TOP, 
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = createStyledButton("Refresh", PRIMARY_COLOR);
        refreshButton.addActionListener(e -> refreshRecords());
        
        JButton deleteButton = createStyledButton("Delete Selected", new Color(244, 67, 54));
        deleteButton.addActionListener(e -> deleteSelectedRecord());
        
        exportButton = createStyledButton("Export to CSV", new Color(76, 175, 80));
        exportButton.addActionListener(e -> exportToCSV());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(exportButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        refreshRecords();
        
        return panel;
    }
    
    private void refreshRecords() {
        try {
            String query = "SELECT id, date, style, sleeve, remarks, cartoon_number, lot_number, branch, customer, "
                         + "size_s, size_m, size_l, size_xl, size_xxl, total, created_at FROM garment_labels "
                         + "UNION ALL "
                         + "SELECT id, date, style, sleeve, remarks, cartoon_number, lot_number, branch, customer, "
                         + "size_s, size_m, size_l, size_xl, size_xxl, total, created_at FROM nipun_pradeep "
                         + "ORDER BY created_at DESC";
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                RecordsTableModel model = (RecordsTableModel) recordsTable.getModel();
                model.setResultSet(rs);
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading records: " + e.getMessage(), "Database Error");
        }
    }
    
    private void deleteSelectedRecord() {
        int selectedRow = recordsTable.getSelectedRow();
        if (selectedRow == -1) {
            showErrorDialog("Please select a record to delete", "No Selection");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this record?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (Integer) recordsTable.getValueAt(selectedRow, 0);
                String customer = (String) recordsTable.getValueAt(selectedRow, 8);
                
                String sql;
                if ("nipun_pradeep".equalsIgnoreCase(customer)) {
                    sql = "DELETE FROM nipun_pradeep WHERE id = ?";
                } else {
                    sql = "DELETE FROM garment_labels WHERE id = ?";
                }
                
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.setInt(1, id);
                    int affectedRows = pstmt.executeUpdate();
                    
                    if (affectedRows > 0) {
                        JOptionPane.showMessageDialog(this, "Record deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshRecords();
                    }
                }
            } catch (SQLException e) {
                showErrorDialog("Error deleting record: " + e.getMessage(), "Database Error");
            }
        }
    }
    
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new java.io.File("label_records.csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try (java.io.PrintWriter out = new java.io.PrintWriter(fileToSave)) {
                RecordsTableModel model = (RecordsTableModel) recordsTable.getModel();
                
                // Write header
                for (int i = 0; i < model.getColumnCount(); i++) {
                    out.print("\"" + model.getColumnName(i) + "\"");
                    if (i < model.getColumnCount() - 1) {
                        out.print(",");
                    }
                }
                out.println();
                
                // Write data
                for (int row = 0; row < model.getRowCount(); row++) {
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        Object value = model.getValueAt(row, col);
                        out.print("\"" + (value != null ? value.toString().replace("\"", "\"\"") : "") + "\"");
                        if (col < model.getColumnCount() - 1) {
                            out.print(",");
                        }
                    }
                    out.println();
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Records exported successfully to:\n" + fileToSave.getAbsolutePath(), 
                    "Export Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                showErrorDialog("Error exporting to CSV: " + e.getMessage(), "Export Error");
            }
        }
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(" LABEL CREATOR");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        headerPanel.add(titleLabel);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new CompoundBorder(
            new LineBorder(SECONDARY_COLOR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0: Lot No
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createStyledLabel("Lot No:"), gbc);
        
        gbc.gridx = 1;
        lotNoField = createStyledTextField();
        lotNoField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
        });
        formPanel.add(lotNoField, gbc);
        
        // Row 1: Branch
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createStyledLabel("Branch:"), gbc);
        
        gbc.gridx = 1;
        branchComboBox = createStyledComboBox(new String[]{"","Dehiwala", "Beruwala", "Colpetty", "Negombo", "Nugegoda", "Battharamulla", "Borella", "Havelock", "Negombo 2", "XXL Garage", "Akkarapatthu", "Wattala", "Kelaniya", "Kandy", "Baseline", "Duplication","Kotte"});
        branchComboBox.addActionListener(e -> updatePreview());
        formPanel.add(branchComboBox, gbc);
        
        // Row 2: Customer
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createStyledLabel("Customer:"), gbc);
        
        gbc.gridx = 1;
        customerComboBox = createStyledComboBox(new String[]{""});
        loadCustomers();
        formPanel.add(customerComboBox, gbc);
        
       
        // Row 3: Date
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createStyledLabel("Date:"), gbc);
        
        gbc.gridx = 1;
        dateField = createStyledTextField();
        dateField.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        formPanel.add(dateField, gbc);
        
        // Row 4: Style
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createStyledLabel("Style:"), gbc);
        
        gbc.gridx = 1;
        styleComboBox = createStyledComboBox(new String[]{"POLO", "HARVEY ENGLAND", "CASA MILANO"});
        formPanel.add(styleComboBox, gbc);
        
        // Row 5: Sleeve
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createStyledLabel("Sleeve:"), gbc);
        
        gbc.gridx = 1;
        sleeveComboBox = createStyledComboBox(new String[]{"L/S", "S/S"});
        formPanel.add(sleeveComboBox, gbc);
        
        // Row 6: Remarks
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(createStyledLabel("Remarks:"), gbc);
        
        gbc.gridx = 1;
        remarksArea = new JTextArea(3, 20);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        remarksArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane remarksScroll = new JScrollPane(remarksArea);
        remarksScroll.setBorder(new LineBorder(SECONDARY_COLOR));
        formPanel.add(remarksScroll, gbc);
        
        // Row 7: Cartoon Number
        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(createStyledLabel("Cartoon Number:"), gbc);
        
        gbc.gridx = 1;
        cartoonNumberField = createStyledTextField();
        formPanel.add(cartoonNumberField, gbc);
        
        // Row 8: Size Quantities
        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(createStyledLabel("Size Quantities:"), gbc);
        
        JPanel sizesPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        sizesPanel.setBackground(Color.WHITE);
        
        String[] sizes = {"S", "M", "L", "XL", "XXL"};
        sizeFields = new JTextField[sizes.length];
        
        for (int i = 0; i < sizes.length; i++) {
            JPanel sizePanel = new JPanel(new BorderLayout(5, 0));
            sizePanel.setBackground(Color.WHITE);
            
            JLabel sizeLabel = new JLabel(sizes[i] + ":", SwingConstants.LEFT);
            sizeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            sizeLabel.setForeground(PRIMARY_COLOR);
            
            sizeFields[i] = new JTextField("0");
            sizeFields[i].setHorizontalAlignment(JTextField.RIGHT);
            sizeFields[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            sizeFields[i].setBorder(new CompoundBorder(
                new LineBorder(SECONDARY_COLOR),
                new EmptyBorder(5, 5, 5, 5)
            ));
            
            sizePanel.add(sizeLabel, BorderLayout.WEST);
            sizePanel.add(sizeFields[i], BorderLayout.CENTER);
            
            sizesPanel.add(sizePanel);
            
            addDocumentListener(sizeFields[i]);
        }
        
        gbc.gridx = 1;
        formPanel.add(sizesPanel, gbc);
        
        // Row 9: Total
        gbc.gridx = 0; gbc.gridy = 9;
        formPanel.add(createStyledLabel("Total:"), gbc);
        
        gbc.gridx = 1;
        totalLabel = new JLabel("0", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalLabel.setForeground(ACCENT_COLOR);
        formPanel.add(totalLabel, gbc);
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        printButton = createStyledButton("1. Print Label", PRIMARY_COLOR);
        saveDBButton = createStyledButton("2. Save", new Color(76, 175, 80));
        clearButton = createStyledButton("Clear Form", new Color(244, 67, 54));
        
        printButton.addActionListener(e -> printLabel());
        saveDBButton.addActionListener(e -> saveToDatabase());
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(printButton);
        buttonPanel.add(saveDBButton);
        buttonPanel.add(clearButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void showCustomerManagementDialog() {
        JDialog dialog = new JDialog(this, "Manage Customers", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        // Create table model
        CustomerTableModel model = new CustomerTableModel();
        JTable customerTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(customerTable);
        
        // Create buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton closeButton = new JButton("Close");
        
        addButton.addActionListener(e -> addCustomer(dialog, model));
        editButton.addActionListener(e -> editCustomer(dialog, model, customerTable));
        deleteButton.addActionListener(e -> deleteCustomer(model, customerTable));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            loadCustomers(); // Refresh the combo box
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Load data
        loadCustomerData(model);
        
        dialog.setVisible(true);
    }
    
    private void loadCustomerData(CustomerTableModel model) {
        try {
            String query = "SELECT id, first_name, last_name FROM customers ORDER BY first_name, last_name";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                model.setData(rs);
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading customers: " + e.getMessage(), "Database Error");
        }
    }
    
    private void addCustomer(JDialog parent, CustomerTableModel model) {
        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        
        int result = JOptionPane.showConfirmDialog(
            parent,
            panel,
            "Add New Customer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String sql = "INSERT INTO customers (first_name, last_name) VALUES (?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.setString(1, firstNameField.getText().trim());
                    pstmt.setString(2, lastNameField.getText().trim());
                    pstmt.executeUpdate();
                    
                    // Refresh the table
                    loadCustomerData(model);
                }
            } catch (SQLException e) {
                showErrorDialog("Error adding customer: " + e.getMessage(), "Database Error");
            }
        }
    }
    
    private void editCustomer(JDialog parent, CustomerTableModel model, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showErrorDialog("Please select a customer to edit", "No Selection");
            return;
        }
        
        int id = (Integer) model.getValueAt(selectedRow, 0);
        String currentFirstName = (String) model.getValueAt(selectedRow, 1);
        String currentLastName = (String) model.getValueAt(selectedRow, 2);
        
        JTextField firstNameField = new JTextField(currentFirstName, 20);
        JTextField lastNameField = new JTextField(currentLastName, 20);
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        
        int result = JOptionPane.showConfirmDialog(
            parent,
            panel,
            "Edit Customer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String sql = "UPDATE customers SET first_name = ?, last_name = ? WHERE id = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.setString(1, firstNameField.getText().trim());
                    pstmt.setString(2, lastNameField.getText().trim());
                    pstmt.setInt(3, id);
                    pstmt.executeUpdate();
                    
                    // Refresh the table
                    loadCustomerData(model);
                }
            } catch (SQLException e) {
                showErrorDialog("Error updating customer: " + e.getMessage(), "Database Error");
            }
        }
    }
    
    private void deleteCustomer(CustomerTableModel model, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showErrorDialog("Please select a customer to delete", "No Selection");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (Integer) model.getValueAt(selectedRow, 0);
                
                String sql = "DELETE FROM customers WHERE id = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                    
                    // Refresh the table
                    loadCustomerData(model);
                }
            } catch (SQLException e) {
                showErrorDialog("Error deleting customer: " + e.getMessage(), "Database Error");
            }
        }
    }
    
    private void loadCustomers() {
        try {
            String query = "SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM customers ORDER BY first_name, last_name";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                customerComboBox.removeAllItems();
                customerComboBox.addItem(""); // Add empty option
                
                while (rs.next()) {
                    customerComboBox.addItem(rs.getString("full_name"));
                }
                
                // Add nipun_pradeep as an option if not already in the list
                boolean hasNipunPradeep = false;
                for (int i = 0; i < customerComboBox.getItemCount(); i++) {
                    if ("nipun_pradeep".equalsIgnoreCase(customerComboBox.getItemAt(i))) {
                        hasNipunPradeep = true;
                        break;
                    }
                }
                
                if (!hasNipunPradeep) {
                    customerComboBox.addItem("nipun_pradeep");
                }
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading customers: " + e.getMessage(), "Database Error");
        }
    }
    
    private JPanel createPreviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);
        
        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        previewArea.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(PRIMARY_COLOR, 2), "Label Preview", 
                TitledBorder.CENTER, TitledBorder.TOP, 
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JScrollPane scrollPane = new JScrollPane(previewArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            new LineBorder(SECONDARY_COLOR),
            new EmptyBorder(5, 5, 5, 5)
        ));
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
        });
        return field;
    }
    
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setBorder(new CompoundBorder(
            new LineBorder(SECONDARY_COLOR),
            new EmptyBorder(5, 5, 5, 5)
        ));
        combo.addActionListener(e -> updatePreview());
        return combo;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.black);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
            new LineBorder(bgColor.darker(), 1),
            new EmptyBorder(8, 20, 8, 20)
        ));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }
            
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void addDocumentListener(JTextField field) {
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            
            private void update() {
                calculateTotal();
                updatePreview();
            }
        });
    }
    
    private void calculateTotal() {
        try {
            int total = 0;
            for (JTextField field : sizeFields) {
                total += Integer.parseInt(field.getText());
            }
            totalLabel.setText(String.valueOf(total));
        } catch (NumberFormatException e) {
            totalLabel.setText("Invalid input");
        }
    }
    
    private void updatePreview() {
        if (!componentsInitialized) return;
        
        StringBuilder preview = new StringBuilder();
        
        // Header section with single line border
        preview.append("+--------------------------------------+\n");
        preview.append("|LOT NO. : ").append(String.format("%-28s", getFieldText(lotNoField))).append("|\n");
        preview.append("| DATE : ").append(String.format("%-30s", getFieldText(dateField))).append("|\n");
        preview.append("| STYLE : ").append(String.format("%-29s", styleComboBox.getSelectedItem())).append("|\n");
        preview.append("| SLEEVE : ").append(String.format("%-28s", sleeveComboBox.getSelectedItem())).append("|\n");
        preview.append("| REMARKS : ").append(String.format("%-27s", remarksArea.getText().isEmpty() ? "-" : remarksArea.getText())).append("|\n");
        preview.append("| CARTON NO. : ").append(String.format("%-24s", getFieldText(cartoonNumberField))).append("|\n");
        preview.append("|BRANCH :").append(String.format("%-30s", branchComboBox.getSelectedItem())).append("|\n");
       
        preview.append("|--------------------------------------|\n");
        
        // Size breakdown (one per line)
        preview.append("| SIZE:S-").append(String.format("%-29s", getFieldText(sizeFields[0]))).append(" |\n");
        preview.append("|      M-").append(String.format("%-29s", getFieldText(sizeFields[1]))).append(" |\n");
        preview.append("|      L-").append(String.format("%-29s", getFieldText(sizeFields[2]))).append(" |\n");
        preview.append("|     XL-").append(String.format("%-28s", getFieldText(sizeFields[3]))).append("  |\n");
        preview.append("|    XXL-").append(String.format("%-27s", getFieldText(sizeFields[4]))).append("   |\n");
        preview.append("|--------------------------------------|\n");
        
        // Footer section with centered AAD
        preview.append("| TOTAL : ").append(String.format("%-29s", totalLabel.getText())).append("|\n");
        preview.append("|                                      |\n");
        preview.append("|               AAD                    |\n");
        preview.append("+--------------------------------------+");
        
        previewArea.setText(preview.toString());
    }
    
    private String getFieldText(JTextField field) {
        return field.getText().isEmpty() ? "-" : field.getText();
    }
    
    private void printLabel() {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            PageFormat pf = job.defaultPage();
            
            // Set paper size to exactly 40mm x 60mm 
            Paper paper = new Paper();
            double width = 60 * 3.5;
            double height = 80 * 3.5;
            paper.setSize(width, height);
            paper.setImageableArea(25, 25, width-20, height-20); // Add small margins
            pf.setPaper(paper);
            pf.setOrientation(PageFormat.PORTRAIT);
            
            job.setPrintable(new Printable() {
                @Override
                public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
                    if (pageIndex > 0) {
                        return Printable.NO_SUCH_PAGE;
                    }
                    
                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                    
                    // Set font and draw the label with border
                    Font font = new Font("Monospaced", Font.BOLD, 8);
                    g2d.setFont(font);
                    
                    // Draw border rectangle
                    g2d.setStroke(new BasicStroke(1.5f)); // Thicker border
                    g2d.drawRect(0, 0, (int)pageFormat.getImageableWidth()-1, (int)pageFormat.getImageableHeight()-1);
                    
                    String[] lines = previewArea.getText().split("\n");
                    int y = 15; // Start position
                    
                    for (String line : lines) {
                        // Center the text horizontally
                        FontMetrics fm = g2d.getFontMetrics();
                        int x = ((int)pageFormat.getImageableWidth() - fm.stringWidth(line)) / 2;
                        
                        g2d.drawString(line, x, y);
                        y += 12; // Line spacing
                    }
                    
                    return Printable.PAGE_EXISTS;
                }
            }, pf);
            
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this, "Label printed successfully", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            showErrorDialog("Error printing label: " + e.getMessage(), "Print Error");
        }
    }
    
    private void saveToDatabase() {
        try {
            String customer = customerComboBox.getSelectedItem().toString();
            
            // Determine which table to use based on customer name
            String tableName = "nipun_pradeep".equalsIgnoreCase(customer) ? "nipun_pradeep" : "garment_labels";
            
            String sql = "INSERT INTO " + tableName + " (date, style, sleeve, remarks, cartoon_number, lot_number, branch, customer, "
                    + "size_s, size_m, size_l, size_xl, size_xxl, total) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    
                    
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, dateField.getText());
                pstmt.setString(2, styleComboBox.getSelectedItem().toString());
                pstmt.setString(3, sleeveComboBox.getSelectedItem().toString());
                pstmt.setString(4, remarksArea.getText());
                pstmt.setString(5, cartoonNumberField.getText());
                pstmt.setString(6, lotNoField.getText());
                pstmt.setString(7, branchComboBox.getSelectedItem().toString());
                pstmt.setString(8, customer);
                pstmt.setInt(9, Integer.parseInt(sizeFields[0].getText()));
                pstmt.setInt(10, Integer.parseInt(sizeFields[1].getText()));
                pstmt.setInt(11, Integer.parseInt(sizeFields[2].getText()));
                pstmt.setInt(12, Integer.parseInt(sizeFields[3].getText()));
                pstmt.setInt(13, Integer.parseInt(sizeFields[4].getText()));
                pstmt.setInt(14, Integer.parseInt(totalLabel.getText()));
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Label data saved to database successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    tabbedPane.setSelectedIndex(2);
                    refreshRecords();
                }
            }
        } catch (SQLException e) {
            showErrorDialog("Database error: " + e.getMessage(), "Database Error");
        } catch (NumberFormatException e) {
            showErrorDialog("Invalid quantity values!", "Validation Error");
        }
    }
    
    private void clearForm() {
        dateField.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        styleComboBox.setSelectedIndex(0);
        sleeveComboBox.setSelectedIndex(0);
        remarksArea.setText("");
        cartoonNumberField.setText("");
        branchComboBox.setSelectedIndex(0);
        customerComboBox.setSelectedIndex(0);
        lotNoField.setText("");
        
        for (JTextField field : sizeFields) {
            field.setText("0");
        }
        
        updatePreview();
    }
    
    private void showErrorDialog(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    @Override
    protected void finalize() throws Throwable {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        super.finalize();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            Label app = new Label();
            app.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            app.setVisible(true);
        });
    }
    
    private class RecordsTableModel extends javax.swing.table.AbstractTableModel {
        private java.util.List<Object[]> data;
        private String[] columnNames = {
            "ID", "Date", "Style", "Sleeve", "Remarks", "Cartoon No", "Lot Number", "Branch", "Customer",
            "S", "M", "L", "XL", "XXL", "Total", "Created At"
        };
        
        public RecordsTableModel() {
            data = new java.util.ArrayList<>();
        }
        
        public void setResultSet(ResultSet rs) throws SQLException {
            data.clear();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i-1] = rs.getObject(i);
                }
                data.add(row);
            }
            
            fireTableDataChanged();
        }
        
        @Override
        public int getRowCount() {
            return data.size();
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
            return data.get(rowIndex)[columnIndex];
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) return Integer.class;
            if (columnIndex >= 9 && columnIndex <= 14) return Integer.class;
            return String.class;
        }
    }
    
    private class CustomerTableModel extends javax.swing.table.AbstractTableModel {
        private java.util.List<Object[]> data;
        private String[] columnNames = {"ID", "First Name", "Last Name"};
        
        public CustomerTableModel() {
            data = new java.util.ArrayList<>();
        }
        
        public void setData(ResultSet rs) throws SQLException {
            data.clear();
            while (rs.next()) {
                Object[] row = new Object[3];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("first_name");
                row[2] = rs.getString("last_name");
                data.add(row);
            }
            fireTableDataChanged();
        }
        
        @Override
        public int getRowCount() {
            return data.size();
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
            return data.get(rowIndex)[columnIndex];
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) return Integer.class;
            return String.class;
        }
    }
}
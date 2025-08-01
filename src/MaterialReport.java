import java.awt.*;
import java.awt.print.*;
import java.sql.*;
import java.text.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class MaterialReport extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/store_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public MaterialReport() {
        setTitle("MATERIAL STOCK BALANCE");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
       
        setLocationRelativeTo(null);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(240, 248, 255);
                Color color2 = new Color(230, 230, 250);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        add(mainPanel);

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("MATERIAL STOCK BALANCE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(25, 25, 112));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Add date label
        JLabel dateLabel = new JLabel("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setBorder(new EmptyBorder(0, 0, 5, 0));
        headerPanel.add(dateLabel, BorderLayout.SOUTH);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Create report table
        MaterialReportTableModel tableModel = new MaterialReportTableModel();
        JTable reportTable = new JTable(tableModel);
        customizeTable(reportTable);

        JScrollPane tableScrollPane = new JScrollPane(reportTable);
        tableScrollPane.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(10, 0, 0, 0),
            new LineBorder(new Color(70, 130, 180), 2)
        ));
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        
        JButton printBtn = createStyledButton("Print Report", new Color(34, 139, 34));
        printBtn.addActionListener(e -> printReport(reportTable));
        buttonPanel.add(printBtn);
        
        JButton refreshBtn = createStyledButton("Refresh", new Color(65, 105, 225));
        refreshBtn.addActionListener(e -> loadReportData(tableModel));
        buttonPanel.add(refreshBtn);
        
        JButton closeBtn = createStyledButton("Close", new Color(178, 34, 34));
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Load initial data
        loadReportData(tableModel);
    }

    private void customizeTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Customize table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.black);
        header.setReorderingAllowed(false);
        
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(200, 200, 200));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 3; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 8) { // Balance column
                    try {
                        double balance = Double.parseDouble(value.toString());
                        if (balance < 0) {
                            c.setBackground(new Color(255, 200, 200));
                            c.setForeground(Color.RED);
                        } else {
                            c.setBackground(new Color(200, 255, 200));
                            c.setForeground(new Color(0, 100, 0));
                        }
                    } catch (NumberFormatException e) {
                        c.setBackground(table.getBackground());
                        c.setForeground(table.getForeground());
                    }
                } else if (column == 9) { // Short/Excess column
                    String val = value.toString();
                    if (val.startsWith("Short")) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(new Color(0, 100, 0));
                    }
                    c.setBackground(table.getBackground());
                } else {
                    c.setBackground(table.getBackground());
                    c.setForeground(table.getForeground());
                }
                
                return c;
            }
        });
    }

    private void loadReportData(MaterialReportTableModel tableModel) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM materials ORDER BY date DESC")) {
            
            java.util.List<MaterialReportRecord> records = new java.util.ArrayList<>();
            
            while (rs.next()) {
                String date = rs.getString("date");
                String lotNo = rs.getString("lot_no");
                String cutNo = rs.getString("cut_no");
                double length = rs.getDouble("length");
                double width = rs.getDouble("width");
                double consumePerUnit = rs.getDouble("consume_per_unit");
                int cutQuantity = rs.getInt("cut_quantity");
                double totalMaterial = rs.getDouble("total_material");
                double balance = rs.getDouble("balance");
                
                String shortExcess = balance < 0 ? 
                    String.format("Short %.2f", Math.abs(balance)) : 
                    String.format("Excess %.2f", balance);
                
                records.add(new MaterialReportRecord(
                    date, lotNo, cutNo, length, width, 
                    consumePerUnit, cutQuantity, totalMaterial, 
                    balance, shortExcess
                ));
            }
            
            tableModel.setRecords(records);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading report data: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void printReport(JTable table) {
        try {
            PrinterJob printerJob = PrinterJob.getPrinterJob();
            printerJob.setJobName("MATERIAL STOCK BALANCE REPORT");
            
            // Set up page format for landscape
            PageFormat pf = printerJob.defaultPage();
            pf.setOrientation(PageFormat.LANDSCAPE);
            
            // Set the printable
            printerJob.setPrintable(new TablePrinter(table, "MATERIAL STOCK BALANCE REPORT"), pf);
            
            if (printerJob.printDialog()) {
                printerJob.print();
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this,
                "Error printing report: " + e.getMessage(),
                "Print Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.black);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bgColor.darker(), 2),
            new EmptyBorder(8, 20, 8, 20)
        ));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.invokeLater(() -> {
                MaterialReport frame = new MaterialReport();
                frame.setVisible(true);
            });
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, 
                "MySQL JDBC Driver not found!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class TablePrinter implements Printable {
    private final JTable table;
    private final String headerText;
    private int[] columnWidths;
    private int currentRow = 0;

    public TablePrinter(JTable table, String headerText) {
        this.table = table;
        this.headerText = headerText;
        this.columnWidths = new int[table.getColumnCount()];
        for (int i = 0; i < table.getColumnCount(); i++) {
            columnWidths[i] = table.getColumnModel().getColumn(i).getWidth();
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.BLACK);
        g2d.translate(pf.getImageableX(), pf.getImageableY());

        // Calculate scale factor to fit table width
        double totalWidth = 0;
        for (int width : columnWidths) {
            totalWidth += width;
        }
        double scale = pf.getImageableWidth() / totalWidth;
        scale = Math.min(scale, 1.0); // Don't scale up, only down if needed
        g2d.scale(scale, scale);

        // Print header
        int y = 50;
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        int headerWidth = g2d.getFontMetrics().stringWidth(headerText);
        int headerX = (int) ((totalWidth - headerWidth/scale) / 2);
        g2d.drawString(headerText, headerX, y);
        
        // Print date
        y += 20;
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        String dateStr = "Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        g2d.drawString(dateStr, 0, y);
        y += 30;

        // Print column headers
        int x = 0;
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < table.getColumnCount(); i++) {
            String colName = table.getColumnName(i);
            g2d.drawString(colName, x + 5, y + 15);
            x += columnWidths[i];
        }
        y += 20;

        // Draw line under header
        g2d.drawLine(0, y, x, y);
        y += 5;

        // Print rows
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        int rowsPerPage = (int) ((pf.getImageableHeight()/scale - y) / table.getRowHeight());
        int startRow = pageIndex * rowsPerPage;
        
        if (startRow >= table.getRowCount()) {
            return NO_SUCH_PAGE;
        }

        int endRow = Math.min(startRow + rowsPerPage, table.getRowCount());
        for (int row = startRow; row < endRow; row++) {
            x = 0;
            for (int col = 0; col < table.getColumnCount(); col++) {
                Object value = table.getValueAt(row, col);
                String text = (value == null) ? "" : value.toString();
                g2d.drawString(text, x + 5, y + 15);
                x += columnWidths[col];
            }
            y += table.getRowHeight();
        }

        // If there are more rows to print, return PAGE_EXISTS
        if (endRow < table.getRowCount()) {
            return PAGE_EXISTS;
        } else {
            // Print page number at bottom
            y += 20;
            String pageStr = "Page " + (pageIndex + 1);
            int pageStrWidth = g2d.getFontMetrics().stringWidth(pageStr);
            g2d.drawString(pageStr, (int)(totalWidth/2 - pageStrWidth/2), y);
            return PAGE_EXISTS;
        }
    }
}

class MaterialReportTableModel extends AbstractTableModel {
    private final String[] columnNames = {
        "Date", "Lot No", "Cut No", "Length (m)", "Width (m)", 
        "Consume per unit", "Cut Quantity", "Total Material (m)", 
        "Balance", "Short/Excess"
    };
    
    private java.util.List<MaterialReportRecord> records = new java.util.ArrayList<>();

    public void setRecords(java.util.List<MaterialReportRecord> records) {
        this.records = records;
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
        MaterialReportRecord record = records.get(rowIndex);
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
            case 9: return record.shortExcess();
            default: return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 6) return Integer.class;
        if (columnIndex == 3 || columnIndex == 4 || columnIndex == 5 || 
            columnIndex == 7 || columnIndex == 8) return Double.class;
        return String.class;
    }
}

record MaterialReportRecord(
    String date, 
    String lotNo, 
    String cutNo, 
    double length, 
    double width, 
    double consumePerUnit, 
    int cutQuantity, 
    double totalMaterial, 
    double balance, 
    String shortExcess
) {}
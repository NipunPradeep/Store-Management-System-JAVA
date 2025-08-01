import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class SmallToolbar extends JFrame {
    
    public SmallToolbar() {
        setTitle("Reports");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        
        
        // Main panel with solid background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(240, 240, 245));
        JLabel header = new JLabel("Reports");
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(new Color(0, 102, 204));
        headerPanel.add(header);
        
        // Tools panel with grid layout
        JPanel toolsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        toolsPanel.setBackground(new Color(240, 240, 245));
        toolsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        // Add tool cards
        addToolCard(toolsPanel, "Material Balance", "⚖️", new Color(0, 150, 136));
        addToolCard(toolsPanel, "Stock Reports", "📈", new Color(63, 81, 181));
        addToolCard(toolsPanel, "Production Tracker", "🏭", new Color(229, 57, 53));
        addToolCard(toolsPanel, "Quality Control", "🔍", new Color(121, 85, 72));
        addToolCard(toolsPanel, "Maintenance", "🔧", new Color(96, 125, 139));
        addToolCard(toolsPanel, "Analytics", "📊", new Color(158, 157, 36));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(toolsPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void addToolCard(JPanel panel, String title, String icon, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        // Icon label
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setForeground(bgColor);
        
        // Title label
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(70, 70, 70));
        
        // Add components to card
        card.add(iconLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        
        // Add click action
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openToolWindow(title);
            }
        });
        
        panel.add(card);
    }
    
    private void openToolWindow(String toolName) {
        if ("Material Balance".equals(toolName)) {
            // Open your existing MaterialReportGenerator
            openMaterialReportGenerator();
        } else {
            JFrame toolFrame = new JFrame(toolName);
            toolFrame.setSize(800, 600);
            toolFrame.setLocationRelativeTo(null);
            
            JPanel content = new JPanel(new BorderLayout());
            content.setBackground(Color.WHITE);
            content.setBorder(new EmptyBorder(20, 20, 20, 20));
            
            JPanel toolContent = new JPanel();
            
            switch(toolName) {
                case "Stock Reports":
                    toolContent = createStockReportsPage();
                    break;
                case "Production Tracker":
                    toolContent = createProductionTrackerPage();
                    break;
                case "Quality Control":
                    toolContent = createQualityControlPage();
                    break;
                case "Maintenance":
                    toolContent = createMaintenancePage();
                    break;
                case "Analytics":
                    toolContent = createAnalyticsPage();
                    break;
                default:
                    toolContent = createDefaultPage(toolName);
            }
            
            content.add(toolContent, BorderLayout.CENTER);
            toolFrame.add(content);
            toolFrame.setVisible(true);
        }
    }
    
    private void openMaterialReportGenerator() {
        // Assuming MaterialReportGenerator is a JFrame
        MaterialReport reportGenerator = new MaterialReport();
        reportGenerator.setVisible(true);
        
        // If MaterialReportGenerator is a JPanel instead, use:
        /*
        JFrame frame = new JFrame("Material Report Generator");
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.add(new MaterialReportGenerator());
        frame.setVisible(true);
        */
    }
    
    private JPanel createStockReportsPage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Stock Reports Content", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProductionTrackerPage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Production Tracker Content", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createQualityControlPage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Quality Control Content", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMaintenancePage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Maintenance Content", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAnalyticsPage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Analytics Content", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDefaultPage(String toolName) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("Content for " + toolName, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.CENTER);
        
        return panel;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new SmallToolbar().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
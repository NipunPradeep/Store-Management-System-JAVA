import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Toolbar extends JFrame {
    
    public Toolbar() {
        setTitle("Store Management System - Man Allen Garment (Pvt) Ltd");
       setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create the main toolbar
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(0, 102, 204));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Add buttons to the toolbar
        addToolbarButton(toolBar, "   Add Member", "👤", new Color(70, 70, 70), 
            e -> new AddMember().setVisible(true));
        
        addToolbarButton(toolBar, "   Add Customer", "👥", new Color(60, 179, 113), 
            e -> new Customeradd().setVisible(true));
        
        addToolbarButton(toolBar, "   Add Products", "📦", new Color(255, 165, 0), 
            e -> new ProductPage().setVisible(true));
        
        addToolbarButton(toolBar, "   GRN", "📝", new Color(147, 112, 219), 
            e -> new GRNPage().setVisible(true));
        
        addToolbarButton(toolBar, "   Color Card", "🎨", new Color(220, 20, 60),
           e -> new GRNPage().setVisible(true));
         
        
        addToolbarButton(toolBar, "  Reports", "📊", new Color(46, 139, 87), 
        e -> new SmallToolbar().setVisible(true));
        
        
        addToolbarButton(toolBar, "   Label", "🖨️", new Color(100, 149, 237), 
           e -> new Label().setVisible(true));
         
        addToolbarButton(toolBar, "   Material Cal", "🧮", new Color(100, 102, 107), 
            e -> new MaterialCalculation().setVisible(true));

        addToolbarButton(toolBar, "   Logout", "🚪", new Color(204, 92, 107), 
            e -> {
                new LoginPage().setVisible(true);
                dispose(); // Close the current toolbar window
            });
        
        // Add the toolbar to the frame
        add(toolBar, BorderLayout.NORTH);
        
        // Add a main content area
        JLabel content = new JLabel("Select an option from the toolbar", SwingConstants.CENTER);
        content.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        content.setForeground(new Color(70, 70, 70));
        add(content, BorderLayout.CENTER);
    }

    private void addToolbarButton(JToolBar toolBar, String text, String icon, 
            Color bgColor, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setIcon(new TextIcon(icon, 24));
        button.setBackground(bgColor);
        button.setForeground(Color.black);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        // Add action to open the corresponding window
        button.addActionListener(action);
        
        toolBar.add(button);
        toolBar.add(Box.createRigidArea(new Dimension(10, 0)));
    }

    // Custom icon class using emoji/text
    private static class TextIcon implements Icon {
        private String text;
        private int size;
        
        public TextIcon(String text, int size) {
            this.text = text;
            this.size = size;
        }
        
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                               RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size));
            g2.setColor(Color.black);
            g2.drawString(text, x, y + size);
            g2.dispose();
        }
        
        @Override
        public int getIconWidth() {
            return size;
        }
        
        @Override
        public int getIconHeight() {
            return size;
        }
    }
    
    // Sample page classes (you should put these in separate files)
    static class MemberPage extends JFrame {
        public MemberPage() {
            setTitle("Add Member");
            setSize(800, 500);
            setLocationRelativeTo(null);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel("Member Management", SwingConstants.CENTER), BorderLayout.CENTER);
            panel.setBackground(new Color(230, 230, 250));
            
            // Add actual form components here
            JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            formPanel.setBackground(new Color(230, 230, 250));
            
            formPanel.add(new JLabel("Member ID:"));
            formPanel.add(new JTextField());
            formPanel.add(new JLabel("Name:"));
            formPanel.add(new JTextField());
            formPanel.add(new JLabel("Address:"));
            formPanel.add(new JTextField());
            formPanel.add(new JLabel("Phone:"));
            formPanel.add(new JTextField());
            
            JButton saveButton = new JButton("Save Member");
            saveButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Member saved!"));
            
            panel.add(formPanel, BorderLayout.CENTER);
            panel.add(saveButton, BorderLayout.SOUTH);
            
            add(panel);
        }
    }
    
    static class CustomerPage extends JFrame {
        public CustomerPage() {
            setTitle("Add Customer");
            setSize(800, 500);
            setLocationRelativeTo(null);
            // Add customer form components here
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel("Customer Management", SwingConstants.CENTER), BorderLayout.CENTER);
            panel.setBackground(new Color(240, 255, 240));
            add(panel);
        }
    }
    
    // Add similar classes for other pages (ProductPage, GRNPage, etc.)
    static class ProductPage extends JFrame {
        public ProductPage() {
            setTitle("Add Product");
            setSize(800, 500);
            setLocationRelativeTo(null);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel("Product Management", SwingConstants.CENTER), BorderLayout.CENTER);
            panel.setBackground(new Color(255, 250, 205));
            add(panel);
        }
    }
    
    static class GRNPage extends JFrame {
        public GRNPage() {
            setTitle("GRN Management");
            setSize(800, 500);
            setLocationRelativeTo(null);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel("GRN Management", SwingConstants.CENTER), BorderLayout.CENTER);
            panel.setBackground(new Color(230, 230, 250));
            add(panel);
        }
    }
    
   
    
    // Add the remaining page classes...
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Toolbar frame = new Toolbar();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
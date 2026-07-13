package utils;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.AbstractBorder;

/**
 * Utility class for consistent UI styling across the application
 */
public class UIHelper {
    
    // Color Scheme
    public static final Color PRIMARY_COLOR = new Color(46, 125, 50);      // Medical Green
    public static final Color PRIMARY_DARK = new Color(27, 94, 32);        // Dark Green
    public static final Color ACCENT_COLOR = new Color(0, 150, 136);       // Teal
    public static final Color SECONDARY_COLOR = new Color(66, 165, 245);   // Blue
    public static final Color SUCCESS_COLOR = new Color(76, 175, 80);      // Light Green
    public static final Color WARNING_COLOR = new Color(255, 152, 0);      // Orange
    public static final Color DANGER_COLOR = new Color(244, 67, 54);       // Red
    public static final Color BACKGROUND_COLOR = new Color(245, 245, 245); // Light Gray
    public static final Color CARD_COLOR = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    
    // Fonts
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font SUBHEADING_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 11);
    
    /**
     * Creates a styled button with icon
     */
    public static JButton createStyledButton(String text, Color bgColor, ImageIcon icon) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
        
        if (icon != null) {
            button.setIcon(icon);
            button.setIconTextGap(8);
        }
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = button.getBackground();
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(brighten(originalColor));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });
        
        return button;
    }
    
    /**
     * Creates a primary action button
     */
    public static JButton createPrimaryButton(String text, ImageIcon icon) {
        return createStyledButton(text, PRIMARY_COLOR, icon);
    }
    
    /**
     * Creates a secondary action button
     */
    public static JButton createSecondaryButton(String text, ImageIcon icon) {
        return createStyledButton(text, SECONDARY_COLOR, icon);
    }
    
    /**
     * Creates a danger action button
     */
    public static JButton createDangerButton(String text, ImageIcon icon) {
        return createStyledButton(text, DANGER_COLOR, icon);
    }
    
    /**
     * Creates a success action button
     */
    public static JButton createSuccessButton(String text, ImageIcon icon) {
        return createStyledButton(text, SUCCESS_COLOR, icon);
    }
    
    /**
     * Creates a styled card panel with shadow
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new ShadowBorder(),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return panel;
    }
    
    /**
     * Creates a titled card panel
     */
    public static JPanel createTitledCardPanel(String title) {
        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(0, 10));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADING_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        return panel;
    }
    
    /**
     * Creates a styled text field
     */
    public static JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(BODY_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return textField;
    }
    
    /**
     * Creates a styled combo box
     */
    public static JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(BODY_FONT);
        comboBox.setBackground(Color.WHITE);
        return comboBox;
    }
    
    /**
     * Creates a styled label
     */
    public static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Creates a heading label
     */
    public static JLabel createHeadingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Creates a title label
     */
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY_DARK);
        return label;
    }

    /**
     * Apply a consistent, modern Look & Feel and default UI settings.
     * Call once at application startup (before creating any Swing components).
     */
    public static void applyGlobalStyle() {
        // Try to set Nimbus LaF if available, otherwise keep default
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            System.err.println("Failed to set Nimbus LookAndFeel: " + ex.getMessage());
        }

        // Fonts and general defaults
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("ToggleButton.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("TableHeader.font", SUBHEADING_FONT);
        UIManager.put("TabbedPane.font", BODY_FONT);
        UIManager.put("ToolTip.font", SMALL_FONT);

        // Component backgrounds
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("Viewport.background", BACKGROUND_COLOR);
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", java.awt.Color.WHITE);
        UIManager.put("TextField.background", java.awt.Color.WHITE);
        UIManager.put("TextField.inactiveBackground", java.awt.Color.WHITE);
        UIManager.put("Table.selectionBackground", new java.awt.Color(232, 245, 233));

        // Improve focus/selection visuals for consistent look
        UIManager.put("Button.focus", java.awt.Color.GRAY);
    }
    
    /**
     * Loads and scales an icon
     */
    public static ImageIcon loadIcon(String path, int width, int height) {
        try {
            java.net.URL iconURL = UIHelper.class.getClassLoader().getResource(path.startsWith("/") ? path.substring(1) : path);
            if (iconURL == null) {
                System.err.println("Failed to load icon: " + path + " (resource not found)");
                return null;
            }
            ImageIcon icon = new ImageIcon(iconURL);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + path + " - " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Brightens a color for hover effect
     */
    private static Color brighten(Color color) {
        int r = Math.min(255, (int)(color.getRed() * 1.1));
        int g = Math.min(255, (int)(color.getGreen() * 1.1));
        int b = Math.min(255, (int)(color.getBlue() * 1.1));
        return new Color(r, g, b);
    }
    
    /**
     * Custom border with shadow effect
     */
    static class ShadowBorder extends AbstractBorder {
        private static final int SHADOW_SIZE = 5;
        private static final Color SHADOW_COLOR = new Color(0, 0, 0, 50);
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw shadow
            g2.setColor(SHADOW_COLOR);
            g2.fillRoundRect(x + SHADOW_SIZE, y + SHADOW_SIZE, 
                           width - SHADOW_SIZE, height - SHADOW_SIZE, 10, 10);
            
            // Draw white background
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, width - SHADOW_SIZE, height - SHADOW_SIZE, 10, 10);
            
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(0, 0, SHADOW_SIZE, SHADOW_SIZE);
        }
    }
    
    /**
     * Creates a styled table
     */
    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(35);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(232, 245, 233));
        table.setSelectionForeground(TEXT_PRIMARY);
        
        // Style header
        table.getTableHeader().setFont(SUBHEADING_FONT);
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
    }
    
    /**
     * Shows a styled success message
     */
    public static void showSuccessMessage(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Shows a styled error message
     */
    public static void showErrorMessage(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Shows a styled confirmation dialog
     */
    public static boolean showConfirmDialog(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

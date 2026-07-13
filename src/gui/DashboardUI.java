package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import models.Admin;
import models.Pharmacist;
import models.User;
import utils.UIHelper;

public class DashboardUI extends JFrame {
    private User loggedInUser;

    public DashboardUI(User user) {
        this.loggedInUser = user;
        initialize();
    }

    private void initialize() {
        setTitle("Pharmacy Management System - Dashboard");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main panel with background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);

        // Top panel with welcome message and logo
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Left side - Logo and title
        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftTop.setBackground(Color.WHITE);
        
        try {
            ImageIcon logoIcon = UIHelper.loadIcon("/assets/icons/logo.png", 50, 50);
            if (logoIcon != null) {
                leftTop.add(new JLabel(logoIcon));
            }
        } catch (Exception e) {
            System.err.println("Logo not found");
        }
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = UIHelper.createTitleLabel("Pharmacy Management System");
        titlePanel.add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Manage your pharmacy efficiently");
        subtitleLabel.setFont(UIHelper.SMALL_FONT);
        subtitleLabel.setForeground(UIHelper.TEXT_SECONDARY);
        titlePanel.add(subtitleLabel);
        
        leftTop.add(titlePanel);
        topPanel.add(leftTop, BorderLayout.WEST);
        
        // Right side - User info
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightTop.setBackground(Color.WHITE);
        
        JLabel userLabel = new JLabel("Welcome, " + loggedInUser.getUsername());
        userLabel.setFont(UIHelper.SUBHEADING_FONT);
        userLabel.setForeground(UIHelper.PRIMARY_DARK);
        rightTop.add(userLabel);
        
        JLabel roleLabel = new JLabel(" (" + loggedInUser.getClass().getSimpleName() + ")");
        roleLabel.setFont(UIHelper.BODY_FONT);
        roleLabel.setForeground(UIHelper.TEXT_SECONDARY);
        rightTop.add(roleLabel);
        
        topPanel.add(rightTop, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center panel with cards
        JPanel centerPanel;
        
        if (loggedInUser instanceof Admin) {
            centerPanel = createAdminDashboard();
        } else if (loggedInUser instanceof Pharmacist) {
            centerPanel = createPharmacistDashboard();
        } else {
            centerPanel = new JPanel();
            centerPanel.add(new JLabel("Unknown user role"));
        }

        mainPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    private JPanel createAdminDashboard() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        centerPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(createDashboardCard("Medicine Management", "Manage medicines and stock", 
            UIHelper.loadIcon("/assets/icons/medicine.png", 64, 64), UIHelper.SUCCESS_COLOR,
            e -> new gui.medicine.MedicineListUI().setVisible(true)), gbc);
        
        gbc.gridx = 1;
        centerPanel.add(createDashboardCard("Customer Management", "Manage customer records", 
            UIHelper.loadIcon("/assets/icons/customer.png", 64, 64), UIHelper.SECONDARY_COLOR,
            e -> new gui.Customer.CustomerListUI().setVisible(true)), gbc);
        
        gbc.gridx = 2;
        centerPanel.add(createDashboardCard("Prescriptions", "Manage prescriptions", 
            UIHelper.loadIcon("/assets/icons/prescription.png", 64, 64), UIHelper.ACCENT_COLOR,
            e -> new gui.Prescription.PrescriptionListUI().setVisible(true)), gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 1;
        centerPanel.add(createDashboardCard("Create Bill", "Generate new bills", 
            UIHelper.loadIcon("/assets/icons/billing.png", 64, 64), UIHelper.WARNING_COLOR,
            e -> new gui.Billing.BillingUI().setVisible(true)), gbc);
        
        gbc.gridx = 1;
        centerPanel.add(createDashboardCard("Bill History", "View all bills", 
            UIHelper.loadIcon("/assets/icons/report.png", 64, 64), new Color(103, 58, 183),
            e -> new gui.Billing.BillHistoryUI().setVisible(true)), gbc);
        
        gbc.gridx = 2;
        centerPanel.add(createDashboardCard("Suppliers", "Manage suppliers", 
            UIHelper.loadIcon("/assets/icons/supplier.png", 64, 64), new Color(121, 85, 72),
            e -> new gui.Supplier.SupplierListUI().setVisible(true)), gbc);
        
        // Row 3 - Logout button centered
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weighty = 0.5;
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoutPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        JButton btnLogout = UIHelper.createDangerButton("Logout", UIHelper.loadIcon("/assets/icons/logout.png", 24, 24));
        btnLogout.setPreferredSize(new Dimension(200, 50));
        btnLogout.setFont(UIHelper.SUBHEADING_FONT);
        btnLogout.addActionListener(e -> logout());
        logoutPanel.add(btnLogout);
        centerPanel.add(logoutPanel, gbc);
        
        return centerPanel;
    }
    
    private JPanel createPharmacistDashboard() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        
        // Cards panel
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        centerPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(createDashboardCard("Prescriptions", "Manage prescriptions", 
            UIHelper.loadIcon("/assets/icons/prescription.png", 64, 64), UIHelper.ACCENT_COLOR,
            e -> new gui.Prescription.PrescriptionListUI().setVisible(true)), gbc);
        
        gbc.gridx = 1;
        centerPanel.add(createDashboardCard("Create Bill", "Generate new bills", 
            UIHelper.loadIcon("/assets/icons/billing.png", 64, 64), UIHelper.WARNING_COLOR,
            e -> new gui.Billing.BillingUI().setVisible(true)), gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 1;
        centerPanel.add(createDashboardCard("Bill History", "View all bills", 
            UIHelper.loadIcon("/assets/icons/report.png", 64, 64), new Color(103, 58, 183),
            e -> new gui.Billing.BillHistoryUI().setVisible(true)), gbc);
        
        gbc.gridx = 1;
        centerPanel.add(createDashboardCard("View Customers", "View customer records", 
            UIHelper.loadIcon("/assets/icons/customer.png", 64, 64), UIHelper.SECONDARY_COLOR,
            e -> new gui.Customer.CustomerListUI().setVisible(true)), gbc);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with logout button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        bottomPanel.setBorder(new EmptyBorder(10, 40, 20, 40));
        
        JButton btnLogout = UIHelper.createDangerButton("Logout", UIHelper.loadIcon("/assets/icons/logout.png", 24, 24));
        btnLogout.setPreferredSize(new Dimension(160, 45));
        btnLogout.setFont(UIHelper.SUBHEADING_FONT);
        btnLogout.addActionListener(e -> logout());
        bottomPanel.add(btnLogout);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        return mainPanel;
    }
    
    private JPanel createDashboardCard(String title, String description, ImageIcon icon, 
                                       Color accentColor, java.awt.event.ActionListener action) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw shadow
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 15, 15);
                
                // Draw card background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 15, 15);
            }
        };
        
        card.setLayout(new BorderLayout(10, 10));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Icon panel with colored background
        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(accentColor);
        iconPanel.setPreferredSize(new Dimension(80, 80));
        iconPanel.setLayout(new GridBagLayout());
        
        if (icon != null) {
            JLabel iconLabel = new JLabel(icon);
            iconPanel.add(iconLabel);
        }
        
        card.add(iconPanel, BorderLayout.WEST);
        
        // Text panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIHelper.HEADING_FONT);
        titleLabel.setForeground(UIHelper.TEXT_PRIMARY);
        textPanel.add(titleLabel);
        
        textPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(UIHelper.BODY_FONT);
        descLabel.setForeground(UIHelper.TEXT_SECONDARY);
        textPanel.add(descLabel);
        
        card.add(textPanel, BorderLayout.CENTER);
        
        // Make card clickable
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.actionPerformed(null);
            }
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(UIHelper.BACKGROUND_COLOR);
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });
        
        return card;
    }
    
    private void logout() {
        new LoginUI().setVisible(true);
        this.dispose();
    }
}

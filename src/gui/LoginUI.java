package gui;

import models.User;
import services.UserService;
import utils.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginUI extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private UserService userService;

    public LoginUI() {
        userService = new UserService();
        initialize();
    }

    private void initialize() {
        setTitle("Pharmacy Management System - Login");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, UIHelper.PRIMARY_COLOR, 
                                                     0, getHeight(), UIHelper.PRIMARY_DARK);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);
        
        // Login card panel
        JPanel loginCard = new JPanel();
        loginCard.setBackground(Color.WHITE);
        loginCard.setPreferredSize(new Dimension(400, 450));
        loginCard.setLayout(new BorderLayout(0, 20));
        loginCard.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        // Top panel with logo
        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.WHITE);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        // Logo
        try {
            ImageIcon logoIcon = new ImageIcon("src/assets/icons/logo.png");
            Image scaledLogo = logoIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(logoLabel);
            topPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        } catch (Exception e) {
            System.err.println("Logo not found");
        }
        
        // Title
        JLabel titleLabel = new JLabel("Pharmacy Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(UIHelper.PRIMARY_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(titleLabel);
        
        topPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        JLabel subtitleLabel = new JLabel("Sign in to continue");
        subtitleLabel.setFont(UIHelper.BODY_FONT);
        subtitleLabel.setForeground(UIHelper.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(subtitleLabel);
        
        loginCard.add(topPanel, BorderLayout.NORTH);
        
        // Center panel with form
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        
        // Username field
        JLabel lblUsername = UIHelper.createStyledLabel("Username");
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblUsername);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        txtUsername = UIHelper.createStyledTextField(20);
        txtUsername.setMaximumSize(new Dimension(320, 40));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(txtUsername);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Password field
        JLabel lblPassword = UIHelper.createStyledLabel("Password");
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblPassword);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(UIHelper.BODY_FONT);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        txtPassword.setMaximumSize(new Dimension(320, 40));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(txtPassword);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Login button
        btnLogin = UIHelper.createPrimaryButton("Login", UIHelper.loadIcon("/assets/icons/user.png", 20, 20));
        btnLogin.setMaximumSize(new Dimension(320, 45));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(btnLogin);
        
        loginCard.add(formPanel, BorderLayout.CENTER);
        
        // Bottom panel with info
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        
        JLabel infoLabel = new JLabel("Default credentials:");
        infoLabel.setFont(UIHelper.SMALL_FONT);
        infoLabel.setForeground(UIHelper.TEXT_SECONDARY);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(infoLabel);
        
        JLabel credLabel = new JLabel("admin/admin123 or pharmacist/pharma123");
        credLabel.setFont(UIHelper.SMALL_FONT);
        credLabel.setForeground(UIHelper.TEXT_SECONDARY);
        credLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(credLabel);
        
        loginCard.add(bottomPanel, BorderLayout.SOUTH);
        
        mainPanel.add(loginCard);
        
        // Add action listeners
        btnLogin.addActionListener(e -> login());
        
        txtPassword.addActionListener(e -> login());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            UIHelper.showErrorMessage(this, "Please enter username and password");
            return;
        }

        User user = userService.authenticate(username, password);
        if (user != null) {
            new DashboardUI(user).setVisible(true);
            this.dispose();
        } else {
            UIHelper.showErrorMessage(this, "Invalid username or password");
            txtPassword.setText("");
            txtUsername.requestFocus();
        }
    }
}

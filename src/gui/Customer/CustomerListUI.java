package gui.Customer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import models.Customer;
import services.CustomerService;
import utils.UIHelper;

public class CustomerListUI extends JFrame {
    private JTable table;
    private CustomerService customerService;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public CustomerListUI() {
        customerService = new CustomerService();
        initialize();
        loadCustomers();
    }

    private void initialize() {
        setTitle("Customer Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);
        
        // Header with search
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Left side - Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titlePanel.setBackground(Color.WHITE);
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/customer.png", 40, 40);
        if (icon != null) {
            titlePanel.add(new JLabel(icon));
        }
        titlePanel.add(UIHelper.createTitleLabel("Customer Management"));
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        // Right side - Search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(Color.WHITE);
        
        txtSearch = UIHelper.createStyledTextField(20);
        txtSearch.setPreferredSize(new Dimension(250, 35));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        
        JButton btnSearch = UIHelper.createSecondaryButton("", UIHelper.loadIcon("/assets/icons/search.png", 20, 20));
        btnSearch.setPreferredSize(new Dimension(45, 35));
        btnSearch.addActionListener(e -> searchCustomers());
        searchPanel.add(btnSearch);
        
        headerPanel.add(searchPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center panel with table
        JPanel centerPanel = UIHelper.createCardPanel();
        centerPanel.setLayout(new BorderLayout());
        centerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        table = new JTable();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIHelper.styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        centerWrapper.setBorder(new EmptyBorder(10, 30, 10, 30));
        centerWrapper.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        JButton btnAdd = UIHelper.createSuccessButton("Add Customer", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        JButton btnView = UIHelper.createSecondaryButton("View Details", UIHelper.loadIcon("/assets/icons/user.png", 20, 20));
        JButton btnDelete = UIHelper.createDangerButton("Delete", UIHelper.loadIcon("/assets/icons/delete.png", 20, 20));
        JButton btnRefresh = UIHelper.createPrimaryButton("Refresh", UIHelper.loadIcon("/assets/icons/customer.png", 18, 18));
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        btnAdd.addActionListener(e -> {
            new AddCustomerUI().setVisible(true);
            this.dispose();
        });

        btnView.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String customerId = (String) model.getValueAt(selectedRow, 0);
                try {
                    List<Customer> customers = customerService.getAllCustomers();
                    Customer customer = null;
                    for (Customer c : customers) {
                        if (c.getId().equals(customerId)) {
                            customer = c;
                            break;
                        }
                    }
                    if (customer != null) {
                        showCustomerDetailsDialog(customer);
                    } else {
                        UIHelper.showErrorMessage(this, "Customer not found!");
                    }
                } catch (SQLException ex) {
                    UIHelper.showErrorMessage(this, "Error loading customer details: " + ex.getMessage());
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a customer to view!");
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String customerId = (String) model.getValueAt(selectedRow, 0);
                String customerName = (String) model.getValueAt(selectedRow, 1);
                
                if (UIHelper.showConfirmDialog(this, "Are you sure you want to delete customer: " + customerName + "?")) {
                    customerService.deleteCustomer(customerId);
                    UIHelper.showSuccessMessage(CustomerListUI.this, "Customer deleted successfully!");
                    loadCustomers();
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a customer to delete!");
            }
        });

        btnRefresh.addActionListener(e -> loadCustomers());

        btnClose.addActionListener(e -> this.dispose());
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerService.getAllCustomers();
            String[] columns = {"ID", "Name", "Phone Number", "Address"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Customer c : customers) {
                String addressStr = "N/A";
                if (c.getAddress() != null) {
                    addressStr = String.format("%s, %s, %s %s",
                        c.getAddress().getStreet(),
                        c.getAddress().getCity(),
                        c.getAddress().getState(),
                        c.getAddress().getPostalCode()
                    );
                }
                model.addRow(new Object[]{
                    c.getId(), 
                    c.getName(), 
                    c.getPhoneNumber(), 
                    addressStr
                });
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading customers: " + ex.getMessage());
        }
    }
    
    private void showCustomerDetailsDialog(Customer customer) {
        JFrame detailsFrame = new JFrame("Customer Details - " + customer.getId());
        detailsFrame.setSize(700, 550);
        detailsFrame.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        detailsFrame.setContentPane(mainPanel);
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titlePanel.setBackground(Color.WHITE);
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/customer.png", 40, 40);
        if (icon != null) {
            titlePanel.add(new JLabel(icon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Customer Details");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = UIHelper.createCardPanel();
        contentPanel.setLayout(new BorderLayout(0, 20));
        contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        // Customer Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        // Personal Information Section
        JPanel personalSection = new JPanel();
        personalSection.setLayout(new BoxLayout(personalSection, BoxLayout.Y_AXIS));
        personalSection.setBackground(Color.WHITE);
        personalSection.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.SECONDARY_COLOR, 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lblPersonal = UIHelper.createHeadingLabel("Personal Information");
        lblPersonal.setForeground(UIHelper.PRIMARY_DARK);
        lblPersonal.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        personalSection.add(lblPersonal);
        personalSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        personalSection.add(createDetailRow("Customer ID:", customer.getId()));
        personalSection.add(Box.createRigidArea(new Dimension(0, 12)));
        personalSection.add(createDetailRow("Full Name:", customer.getName()));
        personalSection.add(Box.createRigidArea(new Dimension(0, 12)));
        personalSection.add(createDetailRow("Phone Number:", customer.getPhoneNumber()));
        
        infoPanel.add(personalSection);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Address Section
        JPanel addressSection = new JPanel();
        addressSection.setLayout(new BoxLayout(addressSection, BoxLayout.Y_AXIS));
        addressSection.setBackground(Color.WHITE);
        addressSection.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.ACCENT_COLOR, 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lblAddress = UIHelper.createHeadingLabel("Address Information");
        lblAddress.setForeground(UIHelper.PRIMARY_DARK);
        lblAddress.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        addressSection.add(lblAddress);
        addressSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        if (customer.getAddress() != null) {
            addressSection.add(createDetailRow("Street:", customer.getAddress().getStreet()));
            addressSection.add(Box.createRigidArea(new Dimension(0, 12)));
            addressSection.add(createDetailRow("City:", customer.getAddress().getCity()));
            addressSection.add(Box.createRigidArea(new Dimension(0, 12)));
            addressSection.add(createDetailRow("State:", customer.getAddress().getState()));
            addressSection.add(Box.createRigidArea(new Dimension(0, 12)));
            addressSection.add(createDetailRow("Postal Code:", customer.getAddress().getPostalCode()));
        } else {
            JLabel lblNoAddress = new JLabel("No address information available");
            lblNoAddress.setFont(UIHelper.BODY_FONT);
            lblNoAddress.setForeground(new Color(150, 150, 150));
            lblNoAddress.setAlignmentX(JLabel.LEFT_ALIGNMENT);
            addressSection.add(lblNoAddress);
        }
        
        infoPanel.add(addressSection);
        
        contentPanel.add(infoPanel, BorderLayout.CENTER);
        
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(10, 30, 10, 30));
        wrapperPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(wrapperPanel, BorderLayout.CENTER);
        
        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);
        btnClose.setPreferredSize(new Dimension(120, 38));
        btnClose.addActionListener(e -> detailsFrame.dispose());
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        detailsFrame.setVisible(true);
    }
    
    private JPanel createDetailRow(String label, String value) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        
        JLabel lblKey = new JLabel(label);
        lblKey.setFont(UIHelper.SUBHEADING_FONT);
        lblKey.setForeground(UIHelper.PRIMARY_DARK);
        lblKey.setPreferredSize(new Dimension(140, 25));
        panel.add(lblKey);
        
        JLabel lblValue = new JLabel(value != null ? value : "N/A");
        lblValue.setFont(UIHelper.BODY_FONT);
        panel.add(lblValue);
        
        return panel;
    }
    
    private void searchCustomers() {
        String searchTerm = txtSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadCustomers();
            return;
        }
        
        try {
            List<Customer> allCustomers = customerService.getAllCustomers();
            String[] columns = {"ID", "Name", "Phone Number", "Address"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Customer c : allCustomers) {
                String id = c.getId().toLowerCase();
                String name = c.getName().toLowerCase();
                String phone = c.getPhoneNumber().toLowerCase();
                
                if (id.contains(searchTerm) || name.contains(searchTerm) || phone.contains(searchTerm)) {
                    String addressStr = "N/A";
                    if (c.getAddress() != null) {
                        addressStr = String.format("%s, %s, %s %s",
                            c.getAddress().getStreet(),
                            c.getAddress().getCity(),
                            c.getAddress().getState(),
                            c.getAddress().getPostalCode()
                        );
                    }
                    model.addRow(new Object[]{
                        c.getId(), 
                        c.getName(), 
                        c.getPhoneNumber(), 
                        addressStr
                    });
                }
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error searching customers: " + ex.getMessage());
        }
    }
}

package gui.Customer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import models.Address;
import models.Customer;
import services.CustomerService;
import utils.UIHelper;

public class AddCustomerUI extends JFrame {
    private JTextField txtId, txtName, txtPhone;
    private JTextField txtStreet, txtCity, txtState, txtZipCode;
    private JButton btnAdd;
    private CustomerService customerService;

    public AddCustomerUI() {
        customerService = new CustomerService();
        initialize();
    }

    private void initialize() {
        setTitle("Add Customer");
        setSize(650, 600);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/customer.png", 40, 40);
        if (icon != null) {
            headerPanel.add(new JLabel(icon));
        }
        headerPanel.add(UIHelper.createTitleLabel("Add New Customer"));
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formCard = UIHelper.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        
        // Customer Information section
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel sectionLabel1 = UIHelper.createHeadingLabel("Customer Information");
        sectionLabel1.setForeground(UIHelper.PRIMARY_COLOR);
        formCard.add(sectionLabel1, gbc);
        gbc.gridwidth = 1;
        
        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(UIHelper.createStyledLabel("Customer ID *"), gbc);
        gbc.gridx = 1;
        txtId = UIHelper.createStyledTextField(20);
        formCard.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(UIHelper.createStyledLabel("Full Name *"), gbc);
        gbc.gridx = 1;
        txtName = UIHelper.createStyledTextField(20);
        formCard.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(UIHelper.createStyledLabel("Phone Number *"), gbc);
        gbc.gridx = 1;
        txtPhone = UIHelper.createStyledTextField(20);
        formCard.add(txtPhone, gbc);
        
        // Address section
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        JLabel sectionLabel2 = UIHelper.createHeadingLabel("Address Details");
        sectionLabel2.setForeground(UIHelper.PRIMARY_COLOR);
        formCard.add(sectionLabel2, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formCard.add(UIHelper.createStyledLabel("Street *"), gbc);
        gbc.gridx = 1;
        txtStreet = UIHelper.createStyledTextField(20);
        formCard.add(txtStreet, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        formCard.add(UIHelper.createStyledLabel("City *"), gbc);
        gbc.gridx = 1;
        txtCity = UIHelper.createStyledTextField(20);
        formCard.add(txtCity, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        formCard.add(UIHelper.createStyledLabel("State *"), gbc);
        gbc.gridx = 1;
        txtState = UIHelper.createStyledTextField(20);
        formCard.add(txtState, gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        formCard.add(UIHelper.createStyledLabel("ZIP Code *"), gbc);
        gbc.gridx = 1;
        txtZipCode = UIHelper.createStyledTextField(20);
        formCard.add(txtZipCode, gbc);
        
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        formWrapper.setBorder(new EmptyBorder(10, 30, 10, 30));
        formWrapper.add(formCard, BorderLayout.CENTER);
        mainPanel.add(formWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnAdd = UIHelper.createSuccessButton("Add Customer", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        btnAdd.setPreferredSize(new Dimension(180, 45));
        btnAdd.setFont(UIHelper.SUBHEADING_FONT);
        
        JButton btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        btnCancel.setPreferredSize(new Dimension(140, 45));
        btnCancel.setFont(UIHelper.SUBHEADING_FONT);
        btnCancel.addActionListener(e -> {
            new CustomerListUI().setVisible(true);
            this.dispose();
        });
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addCustomer());
    }

    private void addCustomer() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String street = txtStreet.getText().trim();
            String city = txtCity.getText().trim();
            String state = txtState.getText().trim();
            String zipCode = txtZipCode.getText().trim();
            
            // Validation
            if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || 
                street.isEmpty() || city.isEmpty() || state.isEmpty() || zipCode.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please fill in all required fields!");
                return;
            }
            
            // Create address object
            Address address = new Address(street, city, state, zipCode);
            
            // Create customer with address
            Customer customer = new Customer(id, name, phone, address);
            
            customerService.addCustomer(customer);
            UIHelper.showSuccessMessage(this, "Customer added successfully!");
            
            // Open CustomerListUI after successful add
            new gui.Customer.CustomerListUI().setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            UIHelper.showErrorMessage(this, "Error: " + ex.getMessage());
        }
    }
}

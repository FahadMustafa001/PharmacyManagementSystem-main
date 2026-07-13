package gui.Supplier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import models.Supplier;
import services.SupplierService;
import utils.UIHelper;

public class AddSupplierUI extends JFrame {
    private JTextField txtId, txtName, txtContactNumber, txtCity;
    private JButton btnAdd, btnCancel;
    private SupplierService supplierService;

    public AddSupplierUI() {
        supplierService = new SupplierService();
        initialize();
    }

    private void initialize() {
        setTitle("Add Supplier");
        setSize(700, 500);
        setLocationRelativeTo(null);

        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titlePanel.setBackground(Color.WHITE);
        
        ImageIcon supplierIcon = UIHelper.loadIcon("/assets/icons/supplier.png", 40, 40);
        if (supplierIcon != null) {
            titlePanel.add(new JLabel(supplierIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Add New Supplier");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center panel with form
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        centerWrapper.setBorder(new EmptyBorder(10, 30, 10, 30));
        
        JPanel formPanel = UIHelper.createCardPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Supplier ID
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Supplier ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtId = UIHelper.createStyledTextField(25);
        txtId.setPreferredSize(new Dimension(350, 40));
        formPanel.add(txtId, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtName = UIHelper.createStyledTextField(25);
        txtName.setPreferredSize(new Dimension(350, 40));
        formPanel.add(txtName, gbc);

        // Contact Number
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Contact Number:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtContactNumber = UIHelper.createStyledTextField(25);
        txtContactNumber.setPreferredSize(new Dimension(350, 40));
        formPanel.add(txtContactNumber, gbc);
        
        // City
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("City:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCity = UIHelper.createStyledTextField(25);
        txtCity.setPreferredSize(new Dimension(350, 40));
        formPanel.add(txtCity, gbc);
        
        centerWrapper.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnAdd = UIHelper.createSuccessButton("Add Supplier", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        
        btnAdd.addActionListener(e -> addSupplier());
        btnCancel.addActionListener(e -> {
            new SupplierListUI().setVisible(true);
            this.dispose();
        });
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addSupplier() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String contact = txtContactNumber.getText().trim();
            String city = txtCity.getText().trim();

            if (id.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Supplier ID!");
                txtId.requestFocus();
                return;
            }
            if (name.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Supplier Name!");
                txtName.requestFocus();
                return;
            }
            if (contact.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Contact Number!");
                txtContactNumber.requestFocus();
                return;
            }
            if (city.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter City!");
                txtCity.requestFocus();
                return;
            }

            Supplier supplier = new Supplier(id, name, contact, city);
            supplierService.addSupplier(supplier);
            UIHelper.showSuccessMessage(this, "Supplier added successfully!");

            new SupplierListUI().setVisible(true);
            this.dispose();
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error: " + ex.getMessage());
        }
    }
}

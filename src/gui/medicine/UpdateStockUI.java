package gui.medicine;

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

import exceptions.MedicineNotFoundException;
import models.Medicine;
import services.MedicineService;
import utils.UIHelper;

public class UpdateStockUI extends JFrame {
    private JTextField txtId, txtStock, txtCurrentStock, txtMedicineName;
    private JButton btnUpdate, btnSearch, btnCancel;
    private MedicineService medicineService;
    private Medicine currentMedicine;

    public UpdateStockUI() {
        medicineService = new MedicineService();
        initialize();
    }

    private void initialize() {
        setTitle("Update Medicine Stock");
        setSize(700, 550);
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
        
        ImageIcon medicineIcon = UIHelper.loadIcon("/assets/icons/medicine.png", 40, 40);
        if (medicineIcon != null) {
            titlePanel.add(new JLabel(medicineIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Update Medicine Stock");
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
        
        // Medicine ID with Search button
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Medicine ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        
        JPanel idPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        idPanel.setBackground(Color.WHITE);
        txtId = UIHelper.createStyledTextField(15);
        txtId.setPreferredSize(new Dimension(250, 40));
        idPanel.add(txtId);
        
        btnSearch = UIHelper.createSecondaryButton("Search", UIHelper.loadIcon("/assets/icons/search.png", 16, 16));
        btnSearch.setPreferredSize(new Dimension(120, 40));
        btnSearch.addActionListener(e -> searchMedicine());
        idPanel.add(btnSearch);
        formPanel.add(idPanel, gbc);
        
        // Medicine Name (read-only)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Medicine Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtMedicineName = UIHelper.createStyledTextField(25);
        txtMedicineName.setPreferredSize(new Dimension(380, 40));
        txtMedicineName.setEditable(false);
        txtMedicineName.setBackground(new Color(240, 240, 240));
        formPanel.add(txtMedicineName, gbc);
        
        // Current Stock (read-only)
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(UIHelper.createStyledLabel("Current Stock:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCurrentStock = UIHelper.createStyledTextField(25);
        txtCurrentStock.setPreferredSize(new Dimension(380, 40));
        txtCurrentStock.setEditable(false);
        txtCurrentStock.setBackground(new Color(240, 240, 240));
        formPanel.add(txtCurrentStock, gbc);

        // New Stock
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel lblNewStock = UIHelper.createStyledLabel("New Stock:");
        lblNewStock.setFont(UIHelper.SUBHEADING_FONT);
        lblNewStock.setForeground(UIHelper.PRIMARY_DARK);
        formPanel.add(lblNewStock, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtStock = UIHelper.createStyledTextField(25);
        txtStock.setPreferredSize(new Dimension(380, 40));
        formPanel.add(txtStock, gbc);
        
        centerWrapper.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnUpdate = UIHelper.createSuccessButton("Update Stock", UIHelper.loadIcon("/assets/icons/edit.png", 20, 20));
        btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        
        btnUpdate.addActionListener(e -> updateStock());
        btnCancel.addActionListener(e -> this.dispose());
        
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void searchMedicine() {
        String medicineId = txtId.getText().trim();
        
        if (medicineId.isEmpty()) {
            UIHelper.showErrorMessage(this, "Please enter a medicine ID!");
            txtId.requestFocus();
            return;
        }
        
        try {
            currentMedicine = medicineService.getMedicine(medicineId);
            if (currentMedicine != null) {
                txtMedicineName.setText(currentMedicine.getName());
                txtCurrentStock.setText(String.valueOf(currentMedicine.getStockQuantity()));
                txtStock.setText("");
                txtStock.requestFocus();
            } else {
                UIHelper.showErrorMessage(this, "Medicine not found with ID: " + medicineId);
                txtMedicineName.setText("");
                txtCurrentStock.setText("");
                currentMedicine = null;
            }
        } catch (SQLException | MedicineNotFoundException ex) {
            UIHelper.showErrorMessage(this, "Error: " + ex.getMessage());
            txtMedicineName.setText("");
            txtCurrentStock.setText("");
            currentMedicine = null;
        }
    }

    private void updateStock() {
        if (currentMedicine == null) {
            UIHelper.showErrorMessage(this, "Please search for a medicine first!");
            txtId.requestFocus();
            return;
        }
        
        String stockText = txtStock.getText().trim();
        
        if (stockText.isEmpty()) {
            UIHelper.showErrorMessage(this, "Please enter a stock value!");
            txtStock.requestFocus();
            return;
        }
        
        try {
            int newStock = Integer.parseInt(stockText);
            if (newStock < 0) {
                UIHelper.showErrorMessage(this, "Stock cannot be negative!");
                txtStock.requestFocus();
                return;
            }
            
            int oldStock = currentMedicine.getStockQuantity();
            currentMedicine.setStockQuantity(newStock);
            
            medicineService.updateMedicine(currentMedicine);
            
            UIHelper.showSuccessMessage(this, 
                String.format("Stock updated successfully!\n\nMedicine: %s\nOld Stock: %d\nNew Stock: %d", 
                    currentMedicine.getName(), oldStock, newStock));
            
            this.dispose();
            
        } catch (NumberFormatException ex) {
            UIHelper.showErrorMessage(this, "Please enter a valid positive number for stock!");
            txtStock.requestFocus();
        } catch (Exception ex) {
            UIHelper.showErrorMessage(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }
}

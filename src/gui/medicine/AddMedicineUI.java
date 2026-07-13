package gui.medicine;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import dao.CategoryDAO;
import exceptions.DatabaseException;
import models.Medicine;
import models.MedicineCategory;
import services.MedicineService;
import utils.UIHelper;

public class AddMedicineUI extends JFrame {
    private JTextField txtId, txtName, txtPrice, txtStock;
    private JComboBox<String> cmbCategory, cmbMedicineType;
    private JButton btnAdd;
    private MedicineService medicineService;
    private CategoryDAO categoryDAO;
    private JPanel typeSpecificPanel;

    public AddMedicineUI() {
        medicineService = new MedicineService();
        categoryDAO = new CategoryDAO();
        initialize();
    }

    private void initialize() {
        setTitle("Add Medicine");
        setSize(600, 550);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/medicine.png", 40, 40);
        if (icon != null) {
            headerPanel.add(new JLabel(icon));
        }
        headerPanel.add(UIHelper.createTitleLabel("Add New Medicine"));
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formCard = UIHelper.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        // Medicine ID
        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(UIHelper.createStyledLabel("Medicine ID *"), gbc);
        gbc.gridx = 1;
        txtId = UIHelper.createStyledTextField(20);
        formCard.add(txtId, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(UIHelper.createStyledLabel("Medicine Name *"), gbc);
        gbc.gridx = 1;
        txtName = UIHelper.createStyledTextField(20);
        formCard.add(txtName, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(UIHelper.createStyledLabel("Category *"), gbc);
        gbc.gridx = 1;
        cmbCategory = new JComboBox<>();
        cmbCategory.setFont(UIHelper.BODY_FONT);
        cmbCategory.setPreferredSize(new Dimension(250, 35));
        loadCategories();
        formCard.add(cmbCategory, gbc);

        // Medicine Type
        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(UIHelper.createStyledLabel("Medicine Type *"), gbc);
        gbc.gridx = 1;
        cmbMedicineType = new JComboBox<>(new String[]{"General", "Tablet", "Syrup", "Injection"});
        cmbMedicineType.setFont(UIHelper.BODY_FONT);
        cmbMedicineType.setPreferredSize(new Dimension(250, 35));
        cmbMedicineType.addActionListener(e -> updateTypeSpecificFields());
        formCard.add(cmbMedicineType, gbc);

        // Price
        gbc.gridx = 0; gbc.gridy = 4;
        formCard.add(UIHelper.createStyledLabel("Price (Rs) *"), gbc);
        gbc.gridx = 1;
        txtPrice = UIHelper.createStyledTextField(20);
        formCard.add(txtPrice, gbc);

        // Stock
        gbc.gridx = 0; gbc.gridy = 5;
        formCard.add(UIHelper.createStyledLabel("Stock Quantity *"), gbc);
        gbc.gridx = 1;
        txtStock = UIHelper.createStyledTextField(20);
        formCard.add(txtStock, gbc);

        // Type-specific panel
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        typeSpecificPanel = new JPanel(new GridBagLayout());
        typeSpecificPanel.setBackground(Color.WHITE);
        formCard.add(typeSpecificPanel, gbc);
        gbc.gridwidth = 1;
        
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        formWrapper.setBorder(new EmptyBorder(10, 30, 10, 30));
        formWrapper.add(formCard, BorderLayout.CENTER);
        mainPanel.add(formWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnAdd = UIHelper.createSuccessButton("Add Medicine", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        btnAdd.setPreferredSize(new Dimension(180, 45));
        btnAdd.setFont(UIHelper.SUBHEADING_FONT);
        
        JButton btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        btnCancel.setPreferredSize(new Dimension(140, 45));
        btnCancel.setFont(UIHelper.SUBHEADING_FONT);
        btnCancel.addActionListener(e -> {
            new MedicineListUI().setVisible(true);
            this.dispose();
        });
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addMedicine());
    }

    private void updateTypeSpecificFields() {
        typeSpecificPanel.removeAll();
        typeSpecificPanel.revalidate();
        typeSpecificPanel.repaint();
    }

    private void loadCategories() {
        try {
            List<MedicineCategory> categories = categoryDAO.getAllCategories();
            cmbCategory.removeAllItems();
            for (MedicineCategory cat : categories) {
                cmbCategory.addItem(cat.getName());
            }
            
            // If no categories exist, add defaults
            if (categories.isEmpty()) {
                cmbCategory.addItem("Antibiotics");
                cmbCategory.addItem("Pain Relief");
                cmbCategory.addItem("Vitamins");
            }
        } catch (DatabaseException e) {
            UIHelper.showErrorMessage(this, "Error loading categories: " + e.getMessage());
            // Add default categories as fallback
            cmbCategory.addItem("Antibiotics");
            cmbCategory.addItem("Pain Relief");
            cmbCategory.addItem("Vitamins");
        }
    }
    
    private String getCategoryIdByName(String categoryName) throws DatabaseException {
        MedicineCategory category = categoryDAO.getCategoryByName(categoryName);
        if (category != null) {
            return category.getId();
        }
        
        // If category doesn't exist, create it with a generated ID
        String newId = generateCategoryId(categoryName);
        categoryDAO.addCategory(new MedicineCategory(newId, categoryName));
        return newId;
    }

    private void addMedicine() {
        try {
            // Validate inputs
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String categoryName = (String) cmbCategory.getSelectedItem();
            String medicineType = (String) cmbMedicineType.getSelectedItem();
            double price;
            int stock;
            
            if (id.isEmpty() || name.isEmpty() || categoryName == null || medicineType == null) {
                UIHelper.showErrorMessage(this, "Please fill in all required fields!");
                return;
            }
            
            try {
                price = Double.parseDouble(txtPrice.getText().trim());
                stock = Integer.parseInt(txtStock.getText().trim());
                
                if (price <= 0 || stock < 0) {
                    throw new NumberFormatException("Price must be greater than 0 and stock cannot be negative");
                }
                
                // Get category ID based on name - use existing categories from database
                String categoryId = getCategoryIdByName(categoryName);
                MedicineCategory category = new MedicineCategory(categoryId, categoryName);
                
                // Create medicine with type
                Medicine med = new Medicine(id, name, category, price, stock);
                
                medicineService.addMedicine(med);
                
                UIHelper.showSuccessMessage(this, "Medicine added successfully!");
                
                // Open MedicineListUI after successful add
                new gui.medicine.MedicineListUI().setVisible(true);
                this.dispose();
                
            } catch (NumberFormatException ex) {
                UIHelper.showErrorMessage(this, "Invalid price or stock! " + ex.getMessage());
            }
            
        } catch (DatabaseException ex) {
            UIHelper.showErrorMessage(this, "Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showErrorMessage(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }
    
    /**
     * Helper method to generate a simple ID for a category
     * In a real application, you might want to use a database sequence or UUID
     */
    private String generateCategoryId(String categoryName) {
        return "CAT_" + categoryName.toUpperCase().replaceAll("\\s+", "_");
    }
}

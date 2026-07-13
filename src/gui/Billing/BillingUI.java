package gui.Billing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import models.Bill;
import models.BillItem;
import models.Customer;
import models.Medicine;
import services.BillingService;
import services.CustomerService;
import services.MedicineService;
import utils.UIHelper;

public class BillingUI extends JFrame {
    private JTextField txtBillId, txtCustomerId, txtCustomerName, txtQuantity;
    private JComboBox<String> cmbMedicine;
    private JButton btnAddItem, btnGenerateBill, btnCancel, btnRemoveItem;
    private JTable tblBillItems;
    private DefaultTableModel billItemsModel;
    private JLabel lblTotal;
    private BillingService billingService;
    private MedicineService medicineService;
    private List<BillItem> items;
    private List<Medicine> medicines;
    private double totalAmount = 0.0;

    public BillingUI() {
        billingService = new BillingService();
        medicineService = new MedicineService();
        items = new ArrayList<>();
        medicines = new ArrayList<>();
        initialize();
        loadMedicines();
        generateBillId();
    }
    
    private void generateBillId() {
        // Generate short unique bill ID (max 6 chars to leave room for item IDs)
        long timestamp = System.currentTimeMillis();
        String billId = "B" + String.valueOf(timestamp).substring(8);
        txtBillId.setText(billId);
    }

    private void initialize() {
        setTitle("Create Bill");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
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
        
        ImageIcon billingIcon = UIHelper.loadIcon("/assets/icons/billing.png", 40, 40);
        if (billingIcon != null) {
            titlePanel.add(new JLabel(billingIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Create New Bill");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center panel - Split into left and right
        JPanel centerWrapper = new JPanel(new BorderLayout(15, 0));
        centerWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        centerWrapper.setBorder(new EmptyBorder(5, 30, 5, 30));
        
        // Left side - Bill Info & Add Items
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        
        // Bill Information Section (Compact)
        JPanel billInfoSection = UIHelper.createCardPanel();
        billInfoSection.setLayout(new BoxLayout(billInfoSection, BoxLayout.Y_AXIS));
        billInfoSection.setBorder(new EmptyBorder(18, 20, 18, 20));
        billInfoSection.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        
        JLabel lblBillInfo = UIHelper.createHeadingLabel("Bill Information");
        lblBillInfo.setForeground(UIHelper.PRIMARY_DARK);
        lblBillInfo.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        billInfoSection.add(lblBillInfo);
        billInfoSection.add(Box.createRigidArea(new Dimension(0, 12)));
        
        // Bill ID Row
        JPanel billIdRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        billIdRow.setBackground(Color.WHITE);
        billIdRow.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        JLabel lblBillId = UIHelper.createStyledLabel("Bill ID:");
        lblBillId.setPreferredSize(new Dimension(110, 32));
        billIdRow.add(lblBillId);
        txtBillId = UIHelper.createStyledTextField(20);
        txtBillId.setPreferredSize(new Dimension(280, 35));
        txtBillId.setEditable(false);
        txtBillId.setBackground(new Color(240, 240, 240));
        billIdRow.add(txtBillId);
        billInfoSection.add(billIdRow);
        billInfoSection.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Customer ID Row
        JPanel custIdRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        custIdRow.setBackground(Color.WHITE);
        custIdRow.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        JLabel lblCustId = UIHelper.createStyledLabel("Customer ID:");
        lblCustId.setPreferredSize(new Dimension(110, 32));
        custIdRow.add(lblCustId);
        txtCustomerId = UIHelper.createStyledTextField(15);
        txtCustomerId.setPreferredSize(new Dimension(180, 35));
        custIdRow.add(txtCustomerId);
        JButton btnFind = UIHelper.createPrimaryButton("Find", UIHelper.loadIcon("/assets/icons/search.png", 16, 16));
        btnFind.setPreferredSize(new Dimension(90, 35));
        btnFind.addActionListener(e -> findCustomer());
        custIdRow.add(btnFind);
        billInfoSection.add(custIdRow);
        billInfoSection.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Customer Name Row
        JPanel custNameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        custNameRow.setBackground(Color.WHITE);
        custNameRow.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        JLabel lblCustName = UIHelper.createStyledLabel("Customer:");
        lblCustName.setPreferredSize(new Dimension(110, 32));
        custNameRow.add(lblCustName);
        txtCustomerName = UIHelper.createStyledTextField(20);
        txtCustomerName.setPreferredSize(new Dimension(280, 35));
        txtCustomerName.setEditable(false);
        txtCustomerName.setBackground(new Color(245, 245, 245));
        custNameRow.add(txtCustomerName);
        billInfoSection.add(custNameRow);
        
        leftPanel.add(billInfoSection);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        
        // Add Items Section (Compact)
        JPanel itemsSection = UIHelper.createCardPanel();
        itemsSection.setLayout(new BoxLayout(itemsSection, BoxLayout.Y_AXIS));
        itemsSection.setBorder(new EmptyBorder(18, 20, 18, 20));
        itemsSection.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        
        JLabel lblAddItems = UIHelper.createHeadingLabel("Add Items");
        lblAddItems.setForeground(UIHelper.PRIMARY_DARK);
        lblAddItems.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        itemsSection.add(lblAddItems);
        itemsSection.add(Box.createRigidArea(new Dimension(0, 12)));
        
        // Medicine Selection Row
        JPanel medicineRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        medicineRow.setBackground(Color.WHITE);
        medicineRow.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        JLabel lblMedicine = UIHelper.createStyledLabel("Medicine:");
        lblMedicine.setPreferredSize(new Dimension(110, 32));
        medicineRow.add(lblMedicine);
        cmbMedicine = UIHelper.createStyledComboBox(new String[]{});
        cmbMedicine.setPreferredSize(new Dimension(380, 36));
        medicineRow.add(cmbMedicine);
        itemsSection.add(medicineRow);
        itemsSection.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Quantity and Add Button Row
        JPanel quantityRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        quantityRow.setBackground(Color.WHITE);
        quantityRow.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        JLabel lblQty = UIHelper.createStyledLabel("Quantity:");
        lblQty.setPreferredSize(new Dimension(110, 32));
        quantityRow.add(lblQty);
        txtQuantity = UIHelper.createStyledTextField(10);
        txtQuantity.setPreferredSize(new Dimension(120, 36));
        quantityRow.add(txtQuantity);
        quantityRow.add(Box.createRigidArea(new Dimension(8, 0)));
        btnAddItem = UIHelper.createSuccessButton("Add Item", UIHelper.loadIcon("/assets/icons/add.png", 18, 18));
        btnAddItem.setPreferredSize(new Dimension(140, 36));
        btnAddItem.addActionListener(e -> addBillItem());
        quantityRow.add(btnAddItem);
        itemsSection.add(quantityRow);
        
        leftPanel.add(itemsSection);
        
        centerWrapper.add(leftPanel, BorderLayout.WEST);
        
        // Right side - Bill Items & Total
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        
        // Bill Items Section
        JPanel billItemsPanel = UIHelper.createCardPanel();
        billItemsPanel.setLayout(new BorderLayout(0, 10));
        billItemsPanel.setBorder(new EmptyBorder(18, 20, 18, 20));
        
        // Header with Remove button
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(Color.WHITE);
        JLabel lblBillItems = UIHelper.createHeadingLabel("Bill Items");
        lblBillItems.setForeground(UIHelper.PRIMARY_DARK);
        tableHeader.add(lblBillItems, BorderLayout.WEST);
        btnRemoveItem = UIHelper.createDangerButton("Remove", UIHelper.loadIcon("/assets/icons/delete.png", 16, 16));
        btnRemoveItem.setPreferredSize(new Dimension(140, 34));
        btnRemoveItem.addActionListener(e -> removeSelectedItem());
        tableHeader.add(btnRemoveItem, BorderLayout.EAST);
        billItemsPanel.add(tableHeader, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Medicine", "Qty", "Unit Price", "Total"};
        billItemsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tblBillItems = new JTable(billItemsModel);
        tblBillItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIHelper.styleTable(tblBillItems);
        tblBillItems.setRowHeight(30);
        tblBillItems.getTableHeader().setPreferredSize(new Dimension(0, 35));
        
        JScrollPane scrollPane = new JScrollPane(tblBillItems);
        scrollPane.setPreferredSize(new Dimension(550, 360));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        billItemsPanel.add(scrollPane, BorderLayout.CENTER);
        
        rightPanel.add(billItemsPanel, BorderLayout.CENTER);
        
        // Total Amount Section
        JPanel totalSection = UIHelper.createCardPanel();
        totalSection.setLayout(new BorderLayout());
        totalSection.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.SUCCESS_COLOR, 3),
            new EmptyBorder(15, 20, 15, 20)
        ));
        totalSection.setBackground(new Color(240, 255, 240));
        
        JLabel lblTotalLabel = new JLabel("TOTAL BILL AMOUNT:");
        lblTotalLabel.setFont(UIHelper.HEADING_FONT);
        lblTotalLabel.setForeground(UIHelper.PRIMARY_DARK);
        totalSection.add(lblTotalLabel, BorderLayout.WEST);
        
        lblTotal = new JLabel("Rs 0.00");
        lblTotal.setFont(new java.awt.Font(UIHelper.TITLE_FONT.getName(), java.awt.Font.BOLD, 32));
        lblTotal.setForeground(UIHelper.SUCCESS_COLOR);
        lblTotal.setHorizontalAlignment(JLabel.RIGHT);
        totalSection.add(lblTotal, BorderLayout.EAST);
        
        rightPanel.add(totalSection, BorderLayout.SOUTH);
        
        centerWrapper.add(rightPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnGenerateBill = UIHelper.createSuccessButton("Generate Bill", UIHelper.loadIcon("/assets/icons/save.png", 20, 20));
        btnGenerateBill.setPreferredSize(new Dimension(180, 42));
        btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        btnCancel.setPreferredSize(new Dimension(130, 42));
        
        btnGenerateBill.addActionListener(e -> generateBill());
        btnCancel.addActionListener(e -> this.dispose());
        
        buttonPanel.add(btnGenerateBill);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadMedicines() {
        try {
            medicines = medicineService.getAllMedicines();
            cmbMedicine.removeAllItems();
            cmbMedicine.addItem("-- Select Medicine --");
            for (Medicine med : medicines) {
                String item = String.format("%s | ID: %s | Price: Rs %.2f | Stock: %d",
                    med.getName(),
                    med.getId(),
                    med.getPrice(),
                    med.getStockQuantity());
                cmbMedicine.addItem(item);
            }
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading medicines: " + ex.getMessage());
        }
    }

    private void addBillItem() {
        try {
            int selectedIndex = cmbMedicine.getSelectedIndex();
            if (selectedIndex <= 0) {
                UIHelper.showErrorMessage(this, "Please select a medicine!");
                return;
            }
            
            String qtyText = txtQuantity.getText().trim();
            if (qtyText.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter quantity!");
                txtQuantity.requestFocus();
                return;
            }
            
            try {
                int qty = Integer.parseInt(qtyText);
                if (qty <= 0) {
                    UIHelper.showErrorMessage(this, "Quantity must be greater than zero!");
                    txtQuantity.requestFocus();
                    return;
                }
                
                Medicine med = medicines.get(selectedIndex - 1); // -1 because of "-- Select Medicine --" placeholder
                
                // Check stock
                if (qty > med.getStockQuantity()) {
                    UIHelper.showErrorMessage(this, "Insufficient stock! Available: " + med.getStockQuantity());
                    return;
                }
                
                BillItem item = new BillItem(med, qty);
                items.add(item);
                
                double itemTotal = qty * med.getPrice();
                totalAmount += itemTotal;
                
                billItemsModel.addRow(new Object[]{
                    med.getName(),
                    String.valueOf(qty),
                    String.format("Rs %.2f", med.getPrice()),
                    String.format("Rs %.2f", itemTotal)
                });
                
                // Update table to show changes
                tblBillItems.revalidate();
                tblBillItems.repaint();
                    
                lblTotal.setText(String.format("Rs %.2f", totalAmount));
                    
                // Clear quantity for next item
                txtQuantity.setText("");
                txtQuantity.requestFocus();
                
            } catch (NumberFormatException ex) {
                UIHelper.showErrorMessage(this, "Please enter a valid quantity (number > 0)!");
                txtQuantity.requestFocus();
            }
        } catch (Exception ex) {
            UIHelper.showErrorMessage(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }
    
    private void removeSelectedItem() {
        int selectedRow = tblBillItems.getSelectedRow();
        if (selectedRow >= 0) {
            if (UIHelper.showConfirmDialog(this, "Remove this item from the bill?")) {
                // Get the item amount to subtract from total
                String amountStr = (String) billItemsModel.getValueAt(selectedRow, 3);
                double itemAmount = Double.parseDouble(amountStr.replace("Rs ", "").trim());
                totalAmount -= itemAmount;
                
                // Remove from list and table
                items.remove(selectedRow);
                billItemsModel.removeRow(selectedRow);
                
                // Update table
                tblBillItems.revalidate();
                tblBillItems.repaint();
                
                lblTotal.setText(String.format("Rs %.2f", totalAmount));
            }
        } else {
            UIHelper.showErrorMessage(this, "Please select an item to remove!");
        }
    }

    private void findCustomer() {
        CustomerService customerService = new CustomerService();
        try {
            String custId = txtCustomerId.getText().trim();
            if (custId.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Customer ID!");
                txtCustomerId.requestFocus();
                return;
            }
            
            Customer customer = customerService.getCustomer(custId);
            if (customer != null) {
                txtCustomerName.setText(customer.getName());
            } else {
                UIHelper.showErrorMessage(this, "Customer not found!");
                txtCustomerName.setText("");
            }
        } catch (exceptions.CustomerNotFoundException ex) {
            UIHelper.showErrorMessage(this, ex.getMessage());
            txtCustomerName.setText("");
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error finding customer: " + ex.getMessage());
        }
    }
    
    private void generateBill() {
        try {
            // Validate inputs
            if (txtCustomerId.getText().trim().isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Customer ID!");
                txtCustomerId.requestFocus();
                return;
            }
            if (txtCustomerName.getText().trim().isEmpty()) {
                UIHelper.showErrorMessage(this, "Please find a valid customer first!");
                txtCustomerId.requestFocus();
                return;
            }
            if (items.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please add at least one item to the bill!");
                return;
            }
            
            // Get customer details
            CustomerService customerService = new CustomerService();
            Customer customer;
            try {
                customer = customerService.getCustomer(txtCustomerId.getText().trim());
            } catch (exceptions.CustomerNotFoundException cnf) {
                UIHelper.showErrorMessage(this, cnf.getMessage());
                return;
            }
            
            // Create new bill with current date
            Bill bill = new Bill(
                txtBillId.getText(),
                customer,
                new Date()
            );
            
            // Add all items to the bill
            for (BillItem item : items) {
                bill.addItem(item);
            }
            
            // Save the bill
            billingService.generateBill(bill);
            UIHelper.showSuccessMessage(this, "Bill generated successfully! Total: Rs " + 
                String.format("%.2f", totalAmount));
            
            // Open BillHistoryUI after successful bill generation
            new BillHistoryUI().setVisible(true);
            this.dispose();
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error generating bill: " + ex.getMessage());
        }
    }
}

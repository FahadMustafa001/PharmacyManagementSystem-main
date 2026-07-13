package gui.Prescription;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import models.Customer;
import models.Medicine;
import models.Prescription;
import models.PrescriptionItem;
import services.MedicineService;
import services.PrescriptionService;
import utils.UIHelper;

public class CreatePrescriptionUI extends JFrame {
    private JTextField txtPrescriptionId, txtCustomerId, txtDoctorName, txtQuantity, txtDosage;
    private JComboBox<String> cmbMedicine;
    private JButton btnAddMedicine, btnSavePrescription, btnCancel;
    private JTextArea txtPrescriptionItems;
    private PrescriptionService prescriptionService;
    private MedicineService medicineService;
    private List<PrescriptionItem> items;
    private List<Medicine> medicines;

    public CreatePrescriptionUI() {
        prescriptionService = new PrescriptionService();
        medicineService = new MedicineService();
        items = new ArrayList<>();
        medicines = new ArrayList<>();
        initialize();
        loadMedicines();
        generatePrescriptionId();
    }
    
    private void generatePrescriptionId() {
        // Generate short unique prescription ID (max 6 chars)
        long timestamp = System.currentTimeMillis();
        String prescriptionId = "P" + String.valueOf(timestamp).substring(8);
        txtPrescriptionId.setText(prescriptionId);
    }

    private void initialize() {
        setTitle("Create Prescription");
        setSize(900, 700);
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
        
        ImageIcon prescriptionIcon = UIHelper.loadIcon("/assets/icons/prescription.png", 40, 40);
        if (prescriptionIcon != null) {
            titlePanel.add(new JLabel(prescriptionIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Create New Prescription");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center panel with form
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(UIHelper.BACKGROUND_COLOR);
        centerWrapper.setBorder(new EmptyBorder(10, 30, 10, 30));
        
        JPanel formPanel = UIHelper.createCardPanel();
        formPanel.setLayout(new BorderLayout(0, 20));
        formPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Top section - Basic info
        JPanel basicInfoPanel = new JPanel(new GridBagLayout());
        basicInfoPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Prescription ID
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        basicInfoPanel.add(UIHelper.createStyledLabel("Prescription ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPrescriptionId = UIHelper.createStyledTextField(20);
        txtPrescriptionId.setPreferredSize(new Dimension(300, 35));
        txtPrescriptionId.setEditable(false);
        txtPrescriptionId.setBackground(new Color(240, 240, 240));
        basicInfoPanel.add(txtPrescriptionId, gbc);

        // Customer ID
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        basicInfoPanel.add(UIHelper.createStyledLabel("Customer ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCustomerId = UIHelper.createStyledTextField(20);
        txtCustomerId.setPreferredSize(new Dimension(300, 35));
        basicInfoPanel.add(txtCustomerId, gbc);

        // Doctor Name
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        basicInfoPanel.add(UIHelper.createStyledLabel("Doctor Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDoctorName = UIHelper.createStyledTextField(20);
        txtDoctorName.setPreferredSize(new Dimension(300, 35));
        basicInfoPanel.add(txtDoctorName, gbc);
        
        formPanel.add(basicInfoPanel, BorderLayout.NORTH);
        
        // Middle section - Medicine selection
        JPanel medicinePanel = new JPanel();
        medicinePanel.setLayout(new BoxLayout(medicinePanel, BoxLayout.Y_AXIS));
        medicinePanel.setBackground(Color.WHITE);
        medicinePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UIHelper.PRIMARY_COLOR, 2), 
                "Add Medicines", 0, 0, UIHelper.SUBHEADING_FONT, UIHelper.PRIMARY_DARK),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JPanel medSelectionPanel = new JPanel(new GridBagLayout());
        medSelectionPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.insets = new Insets(5, 5, 5, 5);
        gbc2.anchor = GridBagConstraints.WEST;
        
        // Medicine dropdown
        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0;
        medSelectionPanel.add(UIHelper.createStyledLabel("Medicine:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0;
        cmbMedicine = UIHelper.createStyledComboBox(new String[]{});
        cmbMedicine.setPreferredSize(new Dimension(350, 35));
        medSelectionPanel.add(cmbMedicine, gbc2);
        
        // Quantity
        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0;
        medSelectionPanel.add(UIHelper.createStyledLabel("Quantity:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0;
        txtQuantity = UIHelper.createStyledTextField(10);
        txtQuantity.setPreferredSize(new Dimension(150, 35));
        medSelectionPanel.add(txtQuantity, gbc2);
        
        // Dosage instructions
        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.weightx = 0;
        medSelectionPanel.add(UIHelper.createStyledLabel("Dosage:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0;
        txtDosage = UIHelper.createStyledTextField(30);
        txtDosage.setPreferredSize(new Dimension(350, 35));
        txtDosage.setText("Take as directed");
        medSelectionPanel.add(txtDosage, gbc2);
        
        medicinePanel.add(medSelectionPanel);
        medicinePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Add Medicine button
        JPanel addBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addBtnPanel.setBackground(Color.WHITE);
        btnAddMedicine = UIHelper.createSecondaryButton("Add Medicine", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        btnAddMedicine.addActionListener(e -> addMedicine());
        addBtnPanel.add(btnAddMedicine);
        medicinePanel.add(addBtnPanel);
        
        medicinePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Added medicines list
        JLabel lblAdded = UIHelper.createStyledLabel("Added Medicines:");
        lblAdded.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        medicinePanel.add(lblAdded);
        medicinePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        txtPrescriptionItems = new JTextArea(8, 40);
        txtPrescriptionItems.setEditable(false);
        txtPrescriptionItems.setFont(UIHelper.BODY_FONT);
        txtPrescriptionItems.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        JScrollPane scrollPane = new JScrollPane(txtPrescriptionItems);
        scrollPane.setAlignmentX(JScrollPane.LEFT_ALIGNMENT);
        medicinePanel.add(scrollPane);
        
        formPanel.add(medicinePanel, BorderLayout.CENTER);
        
        centerWrapper.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        
        btnSavePrescription = UIHelper.createSuccessButton("Save Prescription", UIHelper.loadIcon("/assets/icons/save.png", 20, 20));
        btnCancel = UIHelper.createStyledButton("Cancel", new Color(117, 117, 117), null);
        
        btnSavePrescription.addActionListener(e -> savePrescription());
        btnCancel.addActionListener(e -> {
            new PrescriptionListUI().setVisible(true);
            this.dispose();
        });
        
        buttonPanel.add(btnSavePrescription);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadMedicines() {
        try {
            medicines = medicineService.getAllMedicines();
            cmbMedicine.removeAllItems();
            for (Medicine med : medicines) {
                cmbMedicine.addItem(med.getName() + " (" + med.getId() + ") - Stock: " + med.getStockQuantity());
            }
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading medicines: " + ex.getMessage());
        }
    }

    private void addMedicine() {
        try {
            int selectedIndex = cmbMedicine.getSelectedIndex();
            if (selectedIndex < 0) {
                UIHelper.showErrorMessage(this, "Please select a medicine!");
                return;
            }
            
            Medicine med = medicines.get(selectedIndex);
            String qtyText = txtQuantity.getText().trim();
            
            if (qtyText.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter quantity!");
                return;
            }
            
            int qty = Integer.parseInt(qtyText);
            
            if (qty <= 0) {
                UIHelper.showErrorMessage(this, "Quantity must be greater than 0!");
                return;
            }
            
            if (qty > med.getStockQuantity()) {
                UIHelper.showErrorMessage(this, "Insufficient stock! Available: " + med.getStockQuantity());
                return;
            }
            
            String dosageInstructions = txtDosage.getText().trim();
            if (dosageInstructions.isEmpty()) {
                dosageInstructions = "Take as directed";
            }
            
            PrescriptionItem item = new PrescriptionItem(med, qty, dosageInstructions);
            items.add(item);
            txtPrescriptionItems.append(String.format("%s x %d - %s\n", 
                med.getName(), qty, dosageInstructions));
            
            // Clear fields for next entry
            txtQuantity.setText("");
            txtDosage.setText("Take as directed");
            txtQuantity.requestFocus();
        } catch (NumberFormatException ex) {
            UIHelper.showErrorMessage(this, "Invalid quantity! Please enter a valid number.");
        }
    }

    private void savePrescription() {
        try {
            // Validate inputs
            if (txtPrescriptionId.getText().trim().isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Prescription ID!");
                txtPrescriptionId.requestFocus();
                return;
            }
            if (txtCustomerId.getText().trim().isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Customer ID!");
                txtCustomerId.requestFocus();
                return;
            }
            if (txtDoctorName.getText().trim().isEmpty()) {
                UIHelper.showErrorMessage(this, "Please enter Doctor Name!");
                txtDoctorName.requestFocus();
                return;
            }
            if (items.isEmpty()) {
                UIHelper.showErrorMessage(this, "Please add at least one medicine!");
                return;
            }
            
            // Create a customer object with just the ID - in a real app, you'd want to fetch the full customer details
            Customer customer = new Customer(txtCustomerId.getText(), "", "", null);
            
            // Create the prescription with current date
            Prescription prescription = new Prescription(
                    txtPrescriptionId.getText(),
                    customer,
                    txtDoctorName.getText(),
                    new java.util.Date()
            );
            
            // Add all items to the prescription
            for (PrescriptionItem item : items) {
                prescription.addItem(item);
            }
            
            // Save the prescription
            prescriptionService.createPrescription(prescription);
            UIHelper.showSuccessMessage(this, "Prescription saved successfully!");
            
            // Open PrescriptionListUI after successful save
            new PrescriptionListUI().setVisible(true);
            this.dispose();
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error saving prescription: " + ex.getMessage());
        }
    }
}

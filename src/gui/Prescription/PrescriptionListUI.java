package gui.Prescription;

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

import models.Prescription;
import models.PrescriptionItem;
import services.PrescriptionService;
import utils.UIHelper;

public class PrescriptionListUI extends JFrame {
    private JTable table;
    private PrescriptionService prescriptionService;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public PrescriptionListUI() {
        prescriptionService = new PrescriptionService();
        initialize();
        loadPrescriptions();
    }

    private void initialize() {
        setTitle("Prescription Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        setContentPane(mainPanel);
        
        // Header panel with title and search
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Left side - Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titlePanel.setBackground(Color.WHITE);
        
        ImageIcon prescriptionIcon = UIHelper.loadIcon("/assets/icons/prescription.png", 40, 40);
        if (prescriptionIcon != null) {
            titlePanel.add(new JLabel(prescriptionIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Prescription Management");
        titlePanel.add(titleLabel);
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
        btnSearch.addActionListener(e -> searchPrescriptions());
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
        
        JButton btnCreate = UIHelper.createSuccessButton("Create Prescription", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        JButton btnViewDetails = UIHelper.createSecondaryButton("View Details", UIHelper.loadIcon("/assets/icons/view.png", 20, 20));
        JButton btnDelete = UIHelper.createDangerButton("Delete", UIHelper.loadIcon("/assets/icons/delete.png", 20, 20));
        JButton btnRefresh = UIHelper.createPrimaryButton("Refresh", UIHelper.loadIcon("/assets/icons/prescription.png", 18, 18));
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);

        buttonPanel.add(btnCreate);
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        btnCreate.addActionListener(e -> {
            new CreatePrescriptionUI().setVisible(true);
            this.dispose();
        });

        btnViewDetails.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String prescId = (String) model.getValueAt(selectedRow, 0);
                try {
                    List<Prescription> prescriptions = prescriptionService.getAllPrescriptions();
                    Prescription prescription = null;
                    for (Prescription p : prescriptions) {
                        if (p.getId().equals(prescId)) {
                            prescription = p;
                            break;
                        }
                    }
                    if (prescription != null) {
                        showPrescriptionDetailsDialog(prescription);
                    } else {
                        UIHelper.showErrorMessage(this, "Prescription not found!");
                    }
                } catch (SQLException ex) {
                    UIHelper.showErrorMessage(this, "Error loading prescription details: " + ex.getMessage());
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a prescription to view!");
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String prescId = (String) model.getValueAt(selectedRow, 0);
                String doctor = (String) model.getValueAt(selectedRow, 2);
                
                if (UIHelper.showConfirmDialog(this, "Are you sure you want to delete prescription " + prescId + " by " + doctor + "?")) {
                    try {
                        prescriptionService.deletePrescription(prescId);
                        UIHelper.showSuccessMessage(this, "Prescription deleted successfully!");
                        loadPrescriptions();
                    } catch (SQLException ex) {
                        UIHelper.showErrorMessage(this, "Error deleting prescription: " + ex.getMessage());
                    }
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a prescription to delete!");
            }
        });

        btnRefresh.addActionListener(e -> loadPrescriptions());

        btnClose.addActionListener(e -> this.dispose());
    }

    private void loadPrescriptions() {
        try {
            List<Prescription> prescriptions = prescriptionService.getAllPrescriptions();
            String[] columns = {"Prescription ID", "Customer ID", "Doctor Name", "Medicines", "Date"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Prescription p : prescriptions) {
                StringBuilder meds = new StringBuilder();
                for (PrescriptionItem item : p.getItems()) {
                    meds.append(item.getMedicine().getName())
                        .append(" x ")
                        .append(item.getQuantity())
                        .append("; ");
                }
                model.addRow(new Object[]{
                    p.getId(), 
                    p.getCustomer().getId(),  
                    p.getDoctorName(), 
                    meds.toString(),
                    p.getDate()
                });
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading prescriptions: " + ex.getMessage());
        }
    }
    
    private void showPrescriptionDetailsDialog(Prescription prescription) {
        JFrame detailsFrame = new JFrame("Prescription Details - " + prescription.getId());
        detailsFrame.setSize(800, 600);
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
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/prescription.png", 35, 35);
        if (icon != null) {
            titlePanel.add(new JLabel(icon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Prescription Details");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = UIHelper.createCardPanel();
        contentPanel.setLayout(new BorderLayout(0, 20));
        contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Prescription Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.SECONDARY_COLOR, 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        infoPanel.add(createInfoRow("Prescription ID:", prescription.getId()));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Customer:", prescription.getCustomer().getName() + " (" + prescription.getCustomer().getId() + ")"));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Doctor Name:", prescription.getDoctorName()));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Date:", prescription.getDate().toString()));
        
        contentPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Medicines Table
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(Color.WHITE);
        
        JLabel lblMeds = UIHelper.createHeadingLabel("Prescribed Medicines:");
        tablePanel.add(lblMeds, BorderLayout.NORTH);
        
        String[] columns = {"Medicine", "Dosage", "Quantity"};
        DefaultTableModel medsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (PrescriptionItem item : prescription.getItems()) {
            medsModel.addRow(new Object[]{
                item.getMedicine().getName(),
                item.getDosageInstructions(),
                item.getQuantity()
            });
        }
        
        JTable medsTable = new JTable(medsModel);
        UIHelper.styleTable(medsTable);
        JScrollPane scrollPane = new JScrollPane(medsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        contentPanel.add(tablePanel, BorderLayout.CENTER);
        
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(10, 30, 10, 30));
        wrapperPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(wrapperPanel, BorderLayout.CENTER);
        
        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);
        btnClose.addActionListener(e -> detailsFrame.dispose());
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        detailsFrame.setVisible(true);
    }
    
    private JPanel createInfoRow(String label, String value) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(Color.WHITE);
        
        JLabel lblKey = new JLabel(label);
        lblKey.setFont(UIHelper.SUBHEADING_FONT);
        lblKey.setForeground(UIHelper.PRIMARY_DARK);
        lblKey.setPreferredSize(new Dimension(150, 25));
        panel.add(lblKey);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(UIHelper.BODY_FONT);
        panel.add(lblValue);
        
        return panel;
    }
    
    private void searchPrescriptions() {
        String searchTerm = txtSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadPrescriptions();
            return;
        }
        
        try {
            List<Prescription> allPrescriptions = prescriptionService.getAllPrescriptions();
            String[] columns = {"Prescription ID", "Customer ID", "Doctor Name", "Medicines", "Date"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Prescription p : allPrescriptions) {
                String id = p.getId().toLowerCase();
                String custId = p.getCustomer().getId().toLowerCase();
                String doctor = p.getDoctorName().toLowerCase();
                
                if (id.contains(searchTerm) || custId.contains(searchTerm) || doctor.contains(searchTerm)) {
                    StringBuilder meds = new StringBuilder();
                    for (PrescriptionItem item : p.getItems()) {
                        meds.append(item.getMedicine().getName())
                            .append(" x ")
                            .append(item.getQuantity())
                            .append("; ");
                    }
                    model.addRow(new Object[]{
                        p.getId(), 
                        p.getCustomer().getId(),  
                        p.getDoctorName(), 
                        meds.toString(),
                        p.getDate()
                    });
                }
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error searching prescriptions: " + ex.getMessage());
        }
    }
}

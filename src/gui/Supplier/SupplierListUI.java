package gui.Supplier;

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

import models.Supplier;
import services.SupplierService;
import utils.UIHelper;

public class SupplierListUI extends JFrame {
    private JTable table;
    private SupplierService supplierService;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public SupplierListUI() {
        supplierService = new SupplierService();
        initialize();
        loadSuppliers();
    }

    private void initialize() {
        setTitle("Supplier Management");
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
        
        ImageIcon supplierIcon = UIHelper.loadIcon("/assets/icons/supplier.png", 40, 40);
        if (supplierIcon != null) {
            titlePanel.add(new JLabel(supplierIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Supplier Management");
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
        btnSearch.addActionListener(e -> searchSuppliers());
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
        
        JButton btnAdd = UIHelper.createSuccessButton("Add Supplier", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        JButton btnViewDetails = UIHelper.createSecondaryButton("View Details", UIHelper.loadIcon("/assets/icons/view.png", 20, 20));
        JButton btnDelete = UIHelper.createDangerButton("Delete", UIHelper.loadIcon("/assets/icons/delete.png", 20, 20));
        JButton btnRefresh = UIHelper.createPrimaryButton("Refresh", UIHelper.loadIcon("/assets/icons/supplier.png", 18, 18));
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        btnAdd.addActionListener(e -> {
            new AddSupplierUI().setVisible(true);
            this.dispose();
        });
        
        btnViewDetails.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String supplierId = (String) model.getValueAt(selectedRow, 0);
                String supplierName = (String) model.getValueAt(selectedRow, 1);
                String contactNumber = (String) model.getValueAt(selectedRow, 2);
                String city = (String) model.getValueAt(selectedRow, 3);
                
                showSupplierDetailsDialog(supplierId, supplierName, contactNumber, city);
            } else {
                UIHelper.showErrorMessage(this, "Please select a supplier to view!");
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String supplierId = (String) model.getValueAt(selectedRow, 0);
                String supplierName = (String) model.getValueAt(selectedRow, 1);
                
                if (UIHelper.showConfirmDialog(this, "Are you sure you want to delete supplier: " + supplierName + "?")) {
                    try {
                        supplierService.deleteSupplier(supplierId);
                        UIHelper.showSuccessMessage(this, "Supplier deleted successfully!");
                        loadSuppliers();
                    } catch (SQLException ex) {
                        UIHelper.showErrorMessage(this, "Error deleting supplier: " + ex.getMessage());
                    }
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a supplier to delete!");
            }
        });

        btnRefresh.addActionListener(e -> loadSuppliers());
        btnClose.addActionListener(e -> this.dispose());
    }

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierService.getAllSuppliers();
            String[] columns = {"ID", "Name", "Contact Number", "City"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Supplier s : suppliers) {
                model.addRow(new Object[]{s.getId(), s.getName(), s.getContactNumber(), s.getCity()});
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading suppliers: " + ex.getMessage());
        }
    }
    
    private void showSupplierDetailsDialog(String id, String name, String contact, String city) {
        JFrame detailsFrame = new JFrame("Supplier Details - " + id);
        detailsFrame.setSize(600, 400);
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
        
        ImageIcon icon = UIHelper.loadIcon("/assets/icons/supplier.png", 35, 35);
        if (icon != null) {
            titlePanel.add(new JLabel(icon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Supplier Details");
        titlePanel.add(titleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = UIHelper.createCardPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        infoPanel.add(createDetailRow("Supplier ID:", id));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        infoPanel.add(createDetailRow("Supplier Name:", name));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        infoPanel.add(createDetailRow("Contact Number:", contact));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        infoPanel.add(createDetailRow("City:", city));
        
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
        lblKey.setPreferredSize(new Dimension(160, 25));
        panel.add(lblKey);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(UIHelper.BODY_FONT);
        panel.add(lblValue);
        
        return panel;
    }
    
    private void searchSuppliers() {
        String searchTerm = txtSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadSuppliers();
            return;
        }
        
        try {
            List<Supplier> allSuppliers = supplierService.getAllSuppliers();
            String[] columns = {"ID", "Name", "Contact Number", "City"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Supplier s : allSuppliers) {
                String id = s.getId().toLowerCase();
                String name = s.getName().toLowerCase();
                String contact = s.getContactNumber().toLowerCase();
                String city = s.getCity().toLowerCase();
                
                if (id.contains(searchTerm) || name.contains(searchTerm) || contact.contains(searchTerm) || city.contains(searchTerm)) {
                    model.addRow(new Object[]{s.getId(), s.getName(), s.getContactNumber(), s.getCity()});
                }
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error searching suppliers: " + ex.getMessage());
        }
    }
}

package gui.Billing;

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

import models.Bill;
import models.BillItem;
import services.BillingService;
import utils.UIHelper;

public class BillHistoryUI extends JFrame {
    private JTable table;
    private BillingService billingService;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public BillHistoryUI() {
        billingService = new BillingService();
        initialize();
        loadBills();
    }

    private void initialize() {
        setTitle("Bill History");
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
        
        ImageIcon billIcon = UIHelper.loadIcon("/assets/icons/report.png", 40, 40);
        if (billIcon != null) {
            titlePanel.add(new JLabel(billIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Bill History");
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
        btnSearch.addActionListener(e -> searchBills());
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
        
        JButton btnViewDetails = UIHelper.createSecondaryButton("View Details", UIHelper.loadIcon("/assets/icons/view.png", 20, 20));
        JButton btnDelete = UIHelper.createDangerButton("Delete", UIHelper.loadIcon("/assets/icons/delete.png", 20, 20));
        JButton btnPrint = UIHelper.createPrimaryButton("Print", UIHelper.loadIcon("/assets/icons/print.png", 20, 20));
        JButton btnRefresh = UIHelper.createSuccessButton("Refresh", UIHelper.loadIcon("/assets/icons/report.png", 18, 18));
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);

        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnPrint);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        btnViewDetails.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String billId = (String) model.getValueAt(selectedRow, 0);
                try {
                    List<Bill> bills = billingService.getAllBills();
                    Bill bill = null;
                    for (Bill b : bills) {
                        if (b.getId().equals(billId)) {
                            bill = b;
                            break;
                        }
                    }
                    if (bill != null) {
                        showBillDetailsDialog(bill);
                    } else {
                        UIHelper.showErrorMessage(this, "Bill not found!");
                    }
                } catch (SQLException ex) {
                    UIHelper.showErrorMessage(this, "Error loading bill details: " + ex.getMessage());
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a bill to view!");
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String billId = (String) model.getValueAt(selectedRow, 0);
                String customer = (String) model.getValueAt(selectedRow, 1);
                
                if (UIHelper.showConfirmDialog(this, "Are you sure you want to delete bill " + billId + " for " + customer + "?")) {
                    try {
                        billingService.deleteBill(billId);
                        UIHelper.showSuccessMessage(this, "Bill deleted successfully!");
                        loadBills();
                    } catch (SQLException ex) {
                        UIHelper.showErrorMessage(this, "Error deleting bill: " + ex.getMessage());
                    }
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a bill to delete!");
            }
        });

        btnPrint.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                UIHelper.showSuccessMessage(this, "Print functionality coming soon!");
            } else {
                UIHelper.showErrorMessage(this, "Please select a bill to print!");
            }
        });

        btnRefresh.addActionListener(e -> loadBills());

        btnClose.addActionListener(e -> this.dispose());
    }

    private void loadBills() {
        try {
            List<Bill> bills = billingService.getAllBills();
            String[] columns = {"Bill ID", "Customer", "Date", "Items", "Total"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Bill bill : bills) {
                StringBuilder itemsStr = new StringBuilder();
                for (BillItem item : bill.getItems()) {
                    itemsStr.append(item.getMedicine().getName())
                            .append(" x ")
                            .append(item.getQuantity())
                            .append("; ");
                }
                model.addRow(new Object[]{
                    bill.getId(), 
                    bill.getCustomer().getName(),
                    bill.getDate().toString(),
                    itemsStr.toString(), 
                    String.format("Rs %.2f", bill.getTotalAmount())
                });
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading bills: " + ex.getMessage());
        }
    }
    
    private void showBillDetailsDialog(Bill bill) {
        JFrame detailsFrame = new JFrame("Bill Details - " + bill.getId());
        detailsFrame.setSize(800, 600);
        detailsFrame.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UIHelper.BACKGROUND_COLOR);
        detailsFrame.setContentPane(mainPanel);
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = UIHelper.createTitleLabel("Bill Details");
        headerPanel.add(titleLabel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = UIHelper.createCardPanel();
        contentPanel.setLayout(new BorderLayout(0, 20));
        contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Bill Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.SECONDARY_COLOR, 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        infoPanel.add(createInfoRow("Bill ID:", bill.getId()));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Customer:", bill.getCustomer().getName() + " (" + bill.getCustomer().getId() + ")"));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Date:", bill.getDate().toString()));
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(createInfoRow("Total Amount:", String.format("Rs %.2f", bill.getTotalAmount())));
        
        contentPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Items Table
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(Color.WHITE);
        
        JLabel lblItems = UIHelper.createHeadingLabel("Items:");
        tablePanel.add(lblItems, BorderLayout.NORTH);
        
        String[] columns = {"Medicine", "Quantity", "Unit Price", "Amount"};
        DefaultTableModel itemsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (BillItem item : bill.getItems()) {
            itemsModel.addRow(new Object[]{
                item.getMedicine().getName(),
                item.getQuantity(),
                String.format("Rs %.2f", item.getMedicine().getPrice()),
                String.format("Rs %.2f", item.getQuantity() * item.getMedicine().getPrice())
            });
        }
        
        JTable itemsTable = new JTable(itemsModel);
        UIHelper.styleTable(itemsTable);
        JScrollPane scrollPane = new JScrollPane(itemsTable);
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
        lblKey.setPreferredSize(new Dimension(140, 25));
        panel.add(lblKey);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(UIHelper.BODY_FONT);
        panel.add(lblValue);
        
        return panel;
    }
    
    private void searchBills() {
        String searchTerm = txtSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadBills();
            return;
        }
        
        try {
            List<Bill> allBills = billingService.getAllBills();
            String[] columns = {"Bill ID", "Customer", "Date", "Items", "Total"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Bill bill : allBills) {
                String id = bill.getId().toLowerCase();
                String customer = bill.getCustomer().getName().toLowerCase();
                
                if (id.contains(searchTerm) || customer.contains(searchTerm)) {
                    StringBuilder itemsStr = new StringBuilder();
                    for (BillItem item : bill.getItems()) {
                        itemsStr.append(item.getMedicine().getName())
                                .append(" x ")
                                .append(item.getQuantity())
                                .append("; ");
                    }
                    model.addRow(new Object[]{
                        bill.getId(), 
                        bill.getCustomer().getName(),
                        bill.getDate().toString(),
                        itemsStr.toString(), 
                        String.format("Rs %.2f", bill.getTotalAmount())
                    });
                }
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error searching bills: " + ex.getMessage());
        }
    }
}

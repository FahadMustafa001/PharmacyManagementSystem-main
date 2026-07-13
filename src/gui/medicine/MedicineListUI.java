package gui.medicine;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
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

import models.Medicine;
import services.MedicineService;
import utils.UIHelper;

public class MedicineListUI extends JFrame {
    private JTable table;
    private MedicineService medicineService;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public MedicineListUI() {
        medicineService = new MedicineService();
        initialize();
        loadMedicines();
    }

    private void initialize() {
        setTitle("Medicine Management");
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
        
        ImageIcon medicineIcon = UIHelper.loadIcon("/assets/icons/medicine.png", 40, 40);
        if (medicineIcon != null) {
            titlePanel.add(new JLabel(medicineIcon));
        }
        
        JLabel titleLabel = UIHelper.createTitleLabel("Medicine Management");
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
        btnSearch.addActionListener(e -> searchMedicines());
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
        
        JButton btnAdd = UIHelper.createSuccessButton("Add Medicine", UIHelper.loadIcon("/assets/icons/add.png", 20, 20));
        JButton btnUpdate = UIHelper.createSecondaryButton("Update Stock", UIHelper.loadIcon("/assets/icons/edit.png", 20, 20));
        JButton btnDelete = UIHelper.createDangerButton("Delete", UIHelper.loadIcon("/assets/icons/delete.png", 20, 20));
        JButton btnRefresh = UIHelper.createPrimaryButton("Refresh", UIHelper.loadIcon("/assets/icons/medicine.png", 18, 18));
        JButton btnClose = UIHelper.createStyledButton("Close", new Color(117, 117, 117), null);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        btnAdd.addActionListener(e -> {
            new AddMedicineUI().setVisible(true);
            this.dispose();
        });

        btnUpdate.addActionListener(e -> {
            new UpdateStockUI().setVisible(true);
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String medicineId = (String) model.getValueAt(selectedRow, 0);
                String medicineName = (String) model.getValueAt(selectedRow, 1);
                if (UIHelper.showConfirmDialog(this, "Are you sure you want to delete medicine: " + medicineName + "?")) {
                    try {
                        medicineService.deleteMedicine(medicineId);
                        UIHelper.showSuccessMessage(this, "Medicine deleted successfully!");
                        loadMedicines();
                    } catch (Exception ex) {
                        UIHelper.showErrorMessage(this, "Error: " + ex.getMessage());
                    }
                }
            } else {
                UIHelper.showErrorMessage(this, "Please select a medicine to delete!");
            }
        });

        btnRefresh.addActionListener(e -> loadMedicines());

        btnClose.addActionListener(e -> this.dispose());
    }

    private void loadMedicines() {
        try {
            List<Medicine> medicines = medicineService.getAllMedicines();
            String[] columns = {"ID", "Name", "Category", "Price", "Stock"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Medicine med : medicines) {
                model.addRow(new Object[]{
                    med.getId(),
                    med.getName(),
                    med.getCategory() != null ? med.getCategory().getName() : "N/A",
                    String.format("Rs %.2f", med.getPrice()),
                    med.getStockQuantity()
                });
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error loading medicines: " + ex.getMessage());
        }
    }
    
    private void searchMedicines() {
        String searchTerm = txtSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadMedicines();
            return;
        }
        
        try {
            List<Medicine> allMedicines = medicineService.getAllMedicines();
            String[] columns = {"ID", "Name", "Category", "Price", "Stock"};
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Medicine med : allMedicines) {
                String id = med.getId().toLowerCase();
                String name = med.getName().toLowerCase();
                String category = med.getCategory() != null ? med.getCategory().getName().toLowerCase() : "";
                
                if (id.contains(searchTerm) || name.contains(searchTerm) || category.contains(searchTerm)) {
                    model.addRow(new Object[]{
                        med.getId(),
                        med.getName(),
                        med.getCategory() != null ? med.getCategory().getName() : "N/A",
                        String.format("Rs %.2f", med.getPrice()),
                        med.getStockQuantity()
                    });
                }
            }

            table.setModel(model);
        } catch (SQLException ex) {
            UIHelper.showErrorMessage(this, "Error searching medicines: " + ex.getMessage());
        }
    }
}

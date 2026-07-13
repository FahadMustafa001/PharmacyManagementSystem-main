package gui.medicine;

import models.Medicine;
import services.MedicineService;
import exceptions.MedicineNotFoundException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class SearchMedicineUI extends JFrame {
    private JTextField txtId;
    private JButton btnSearch;
    private JTextArea txtResult;
    private MedicineService medicineService;

    public SearchMedicineUI() {
        medicineService = new MedicineService();
        initialize();
    }

    private void initialize() {
        setTitle("Search Medicine");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        txtId = new JTextField();
        btnSearch = new JButton("Search");
        topPanel.add(new JLabel("Medicine ID:"));
        topPanel.add(txtId);
        topPanel.add(btnSearch);

        add(topPanel, BorderLayout.NORTH);

        txtResult = new JTextArea();
        txtResult.setEditable(false);
        add(new JScrollPane(txtResult), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> searchMedicine());
    }

    private void searchMedicine() {
        String medicineId = txtId.getText().trim();
        if (medicineId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a medicine ID", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Medicine med = medicineService.getMedicine(medicineId);
            if (med != null) {
                StringBuilder result = new StringBuilder();
                result.append(String.format("%-15s: %s%n", "ID", med.getId()));
                result.append(String.format("%-15s: %s%n", "Name", med.getName()));
                result.append(String.format("%-15s: %s%n", "Category", 
                    med.getCategory() != null ? med.getCategory().getName() : "N/A"));
                result.append(String.format("%-15s: $%.2f%n", "Price", med.getPrice()));
                result.append(String.format("%-15s: %d", "Stock", med.getStockQuantity()));
                
                txtResult.setText(result.toString());
            } else {
                txtResult.setText("No medicine found with ID: " + medicineId);
            }
        } catch (SQLException ex) {
            txtResult.setText("Database error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (MedicineNotFoundException ex) {
            txtResult.setText("Medicine not found with ID: " + medicineId);
        } catch (Exception ex) {
            txtResult.setText("An unexpected error occurred: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

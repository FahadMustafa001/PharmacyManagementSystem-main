package gui.medicine;

import services.MedicineService;

import javax.swing.*;
import java.awt.*;

public class DeleteMedicineUI extends JFrame {
    private JTextField txtId;
    private JButton btnDelete;
    private MedicineService medicineService;

    public DeleteMedicineUI() {
        medicineService = new MedicineService();
        initialize();
    }

    private void initialize() {
        setTitle("Delete Medicine");
        setSize(350, 150);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(2, 2, 10, 10));

        add(new JLabel("Medicine ID:"));
        txtId = new JTextField();
        add(txtId);

        btnDelete = new JButton("Delete");
        add(btnDelete);

        btnDelete.addActionListener(e -> deleteMedicine());
    }

    private void deleteMedicine() {
        medicineService.deleteMedicine(txtId.getText());
        JOptionPane.showMessageDialog(this, "Medicine deleted successfully!");
        this.dispose();
    }
}

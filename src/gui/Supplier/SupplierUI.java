package gui.Supplier;

import javax.swing.*;
import java.awt.*;

public class SupplierUI extends JFrame {

    public SupplierUI() {
        initialize();
    }

    private void initialize() {
        setTitle("Supplier Management");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        JButton btnAddSupplier = new JButton("Add Supplier");
        JButton btnViewSuppliers = new JButton("View Suppliers");
        JButton btnClose = new JButton("Close");

        add(btnAddSupplier);
        add(btnViewSuppliers);
        add(btnClose);

        btnAddSupplier.addActionListener(e -> new AddSupplierUI().setVisible(true));
        btnViewSuppliers.addActionListener(e -> new SupplierListUI().setVisible(true));
        btnClose.addActionListener(e -> this.dispose());
    }
}

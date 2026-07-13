package gui.Customer;
import javax.swing.*;
import java.awt.*;

public class CustomerUI extends JFrame {

    public CustomerUI() {
        initialize();
    }

    private void initialize() {
        setTitle("Customer Management");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        JButton btnAddCustomer = new JButton("Add Customer");
        JButton btnViewCustomers = new JButton("View Customers");
        JButton btnClose = new JButton("Close");

        add(btnAddCustomer);
        add(btnViewCustomers);
        add(btnClose);

        btnAddCustomer.addActionListener(e -> new AddCustomerUI().setVisible(true));
        btnViewCustomers.addActionListener(e -> new CustomerListUI().setVisible(true));
        btnClose.addActionListener(e -> this.dispose());
    }
}

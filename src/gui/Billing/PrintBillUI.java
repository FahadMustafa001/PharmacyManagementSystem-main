package gui.Billing;

import models.Bill;
import models.BillItem;
import services.BillingService;

import javax.swing.*;
import java.awt.*;
// import java.sql.SQLException;

public class PrintBillUI extends JFrame {
    private JTextField txtBillId;
    private JButton btnPrint;
    private JTextArea txtBillDetails;

    public PrintBillUI() {
        new BillingService();
        initialize();
    }

    private void initialize() {
        setTitle("Print Bill");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        txtBillId = new JTextField();
        btnPrint = new JButton("Print Bill");

        topPanel.add(new JLabel("Bill ID:"));
        topPanel.add(txtBillId);
        topPanel.add(btnPrint);

        add(topPanel, BorderLayout.NORTH);

        txtBillDetails = new JTextArea();
        txtBillDetails.setEditable(false);
        add(new JScrollPane(txtBillDetails), BorderLayout.CENTER);

        btnPrint.addActionListener(e -> printBill());
    }

    private void printBill() {
        // Note: You'll need to implement getBill in BillingService
        // For now, we'll use a placeholder that returns null
        Bill bill = null; // Replace with actual implementation:
                          // billingService.getBill(txtBillId.getText());
        if (bill == null) {
            txtBillDetails.setText("Bill not found!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Bill ID: ").append(bill.getId()).append("\n");
        sb.append("Customer: ").append(bill.getCustomer().getName()).append("\n");
        sb.append("Date: ").append(bill.getDate()).append("\n\n");
        sb.append("Items:\n");
        for (BillItem item : bill.getItems()) {
            sb.append(item.getMedicine().getName())
                    .append(" x ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(item.getQuantity() * item.getMedicine().getPrice())
                    .append("\n");
        }
        sb.append("\nTotal: $").append(String.format("%.2f", bill.getTotalAmount()));
        txtBillDetails.setText(sb.toString());
    }
}

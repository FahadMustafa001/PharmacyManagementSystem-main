package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Bill;
import models.BillItem;
import models.Customer;

public class BillDAO {

    public void addBill(Bill bill) throws SQLException {
        Connection conn = null;
        PreparedStatement billStmt = null;
        PreparedStatement itemStmt = null;
        PreparedStatement stockStmt = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Insert Bill
            String billSql = "INSERT INTO bills (id, customer_id, bill_date, total_amount) VALUES (?, ?, ?, ?)";
            billStmt = conn.prepareStatement(billSql);
            billStmt.setString(1, bill.getId());
            billStmt.setString(2, bill.getCustomer().getId());
            billStmt.setDate(3, new java.sql.Date(bill.getDate().getTime()));
            billStmt.setDouble(4, bill.getTotalAmount());
            billStmt.executeUpdate();
            
            // Insert Bill Items with shorter IDs
            String itemSql = "INSERT INTO bill_items (id, bill_id, medicine_id, quantity, price) VALUES (?, ?, ?, ?, ?)";
            itemStmt = conn.prepareStatement(itemSql);
            int itemIndex = 1;
            for (BillItem item : bill.getItems()) {
                // Use short format: billId + itemIndex (e.g., B123451)
                itemStmt.setString(1, bill.getId() + itemIndex);
                itemStmt.setString(2, bill.getId());
                itemStmt.setString(3, item.getMedicine().getId());
                itemStmt.setInt(4, item.getQuantity());
                itemStmt.setDouble(5, item.getPrice());
                itemStmt.addBatch();
                itemIndex++;
            }
            itemStmt.executeBatch();
            
            // Update Medicine Stock
            String stockSql = "UPDATE medicines SET stock_quantity = stock_quantity - ? WHERE id = ?";
            stockStmt = conn.prepareStatement(stockSql);
            for (BillItem item : bill.getItems()) {
                stockStmt.setInt(1, item.getQuantity());
                stockStmt.setString(2, item.getMedicine().getId());
                stockStmt.addBatch();
            }
            stockStmt.executeBatch();
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Transaction rolled back: " + e.getMessage());
                } catch (SQLException ex) {
                    System.err.println("Rollback error: " + ex.getMessage());
                }
            }
            throw new SQLException("Failed to generate bill: " + e.getMessage(), e);
        } finally {
            try {
                if (billStmt != null) billStmt.close();
                if (itemStmt != null) itemStmt.close();
                if (stockStmt != null) stockStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    public List<Bill> listAllBills() throws SQLException {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT b.id, b.customer_id, b.bill_date, b.total_amount, c.name AS customer_name, c.phone, c.street, c.city, c.state, c.postal_code " +
                     "FROM bills b JOIN customers c ON b.customer_id=c.id";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Customer customer = new Customer(rs.getString("customer_id"), rs.getString("customer_name"),
                        rs.getString("phone"),
                        new models.Address(rs.getString("street"), rs.getString("city"), rs.getString("state"), rs.getString("postal_code")));
                Bill bill = new Bill(rs.getString("id"), customer, rs.getDate("bill_date"));
               
                // Load bill items using same connection
                loadBillItems(conn, bill);
                
                bills.add(bill);
            }
            rs.close();
            stmt.close();
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
        return bills;
    }

    private void loadBillItems(Connection conn, Bill bill) throws SQLException {
        String sql = "SELECT bi.*, m.name, m.price, m.stock_quantity, m.category_id FROM bill_items bi " +
                     "JOIN medicines m ON bi.medicine_id = m.id WHERE bi.bill_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bill.getId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                models.Medicine medicine = new models.Medicine(
                    rs.getString("medicine_id"),
                    rs.getString("name"),
                    new models.MedicineCategory(rs.getString("category_id"), ""),
                    rs.getDouble("price"),
                    rs.getInt("stock_quantity")
                );
                BillItem item = new BillItem(medicine, rs.getInt("quantity"));
                bill.addItem(item);
            }
        }
    }

    public void deleteBill(String id) throws SQLException {
        String sql = "DELETE FROM bills WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}

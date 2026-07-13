package dao;

// import models.Medicine;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Customer;
import models.Prescription;
import models.PrescriptionItem;

public class PrescriptionDAO {

    public void addPrescription(Prescription prescription) throws SQLException {
        Connection conn = null;
        PreparedStatement prescStmt = null;
        PreparedStatement itemStmt = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Insert Prescription
            String sql = "INSERT INTO prescriptions (id, customer_id, doctor_name, prescription_date) VALUES (?, ?, ?, ?)";
            prescStmt = conn.prepareStatement(sql);
            prescStmt.setString(1, prescription.getId());
            prescStmt.setString(2, prescription.getCustomer().getId());
            prescStmt.setString(3, prescription.getDoctorName());
            prescStmt.setDate(4, new java.sql.Date(prescription.getDate().getTime()));
            prescStmt.executeUpdate();
            
            // Insert Prescription Items with shorter IDs
            String itemSql = "INSERT INTO prescription_items (id, prescription_id, medicine_id, quantity, dosage_instructions) VALUES (?, ?, ?, ?, ?)";
            itemStmt = conn.prepareStatement(itemSql);
            int itemIndex = 1;
            for (PrescriptionItem item : prescription.getItems()) {
                // Use short format: prescriptionId + itemIndex (e.g., P123451)
                itemStmt.setString(1, prescription.getId() + itemIndex);
                itemStmt.setString(2, prescription.getId());
                itemStmt.setString(3, item.getMedicine().getId());
                itemStmt.setInt(4, item.getQuantity());
                itemStmt.setString(5, item.getDosageInstructions());
                itemStmt.addBatch();
                itemIndex++;
            }
            itemStmt.executeBatch();
            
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
            throw new SQLException("Failed to save prescription: " + e.getMessage(), e);
        } finally {
            try {
                if (prescStmt != null) prescStmt.close();
                if (itemStmt != null) itemStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    public List<Prescription> listAllPrescriptions() throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();
        String sql = "SELECT p.id, p.customer_id, p.doctor_name, p.prescription_date, c.name AS customer_name, c.phone, c.street, c.city, c.state, c.postal_code " +
                     "FROM prescriptions p JOIN customers c ON p.customer_id=c.id";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Customer customer = new Customer(rs.getString("customer_id"), rs.getString("customer_name"),
                        rs.getString("phone"),
                        new models.Address(rs.getString("street"), rs.getString("city"), rs.getString("state"), rs.getString("postal_code")));
                Prescription prescription = new Prescription(rs.getString("id"), customer, rs.getString("doctor_name"), rs.getDate("prescription_date"));
           
                // Load prescription items using same connection
                loadPrescriptionItems(conn, prescription);
                
                prescriptions.add(prescription);
            }
            rs.close();
            stmt.close();
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
        return prescriptions;
    }

    private void loadPrescriptionItems(Connection conn, Prescription prescription) throws SQLException {
        String sql = "SELECT pi.*, m.name, m.price, m.stock_quantity, m.category_id FROM prescription_items pi " +
                     "JOIN medicines m ON pi.medicine_id = m.id WHERE pi.prescription_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prescription.getId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                models.Medicine medicine = new models.Medicine(
                    rs.getString("medicine_id"),
                    rs.getString("name"),
                    new models.MedicineCategory(rs.getString("category_id"), ""),
                    rs.getDouble("price"),
                    rs.getInt("stock_quantity")
                );
                PrescriptionItem item = new PrescriptionItem(
                    medicine,
                    rs.getInt("quantity"),
                    rs.getString("dosage_instructions")
                );
                prescription.addItem(item);
            }
        }
    }

    public void deletePrescription(String id) throws SQLException {
        String sql = "DELETE FROM prescriptions WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}

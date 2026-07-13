package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Supplier;

public class SupplierDAO {

    public void addSupplier(Supplier supplier) throws SQLException {
        String sql = "INSERT INTO suppliers (id, name, contact_number, city) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, supplier.getId());
            stmt.setString(2, supplier.getName());
            stmt.setString(3, supplier.getContactNumber());
            stmt.setString(4, supplier.getCity());
            stmt.executeUpdate();
        }
    }

    public List<Supplier> listAllSuppliers() throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT id, name, contact_number, city FROM suppliers";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Supplier supplier = new Supplier(
                    rs.getString("id"), 
                    rs.getString("name"), 
                    rs.getString("contact_number"),
                    rs.getString("city")
                );
                suppliers.add(supplier);
            }
        }
        return suppliers;
    }

    public void deleteSupplier(String id) throws SQLException {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Medicine;
import models.MedicineCategory;

public class MedicineDAO {

    public void addMedicine(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines (id, name, category_id, price, stock_quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicine.getId());
            stmt.setString(2, medicine.getName());
            stmt.setString(3, medicine.getCategory().getId());
            stmt.setDouble(4, medicine.getPrice());
            stmt.setInt(5, medicine.getStockQuantity());
            stmt.executeUpdate();
        }
    }

    public void updateMedicine(Medicine medicine) throws SQLException {
        String sql = "UPDATE medicines SET name=?, category_id=?, price=?, stock_quantity=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getCategory().getId());
            stmt.setDouble(3, medicine.getPrice());
            stmt.setInt(4, medicine.getStockQuantity());
            stmt.setString(5, medicine.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteMedicine(String id) throws SQLException {
        String sql = "DELETE FROM medicines WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }

    public Medicine searchMedicine(String id) throws SQLException {
        String sql = "SELECT m.id, m.name, m.price, m.stock_quantity, c.id AS category_id, c.name AS category_name " +
                     "FROM medicines m JOIN medicine_categories c ON m.category_id=c.id WHERE m.id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                MedicineCategory category = new MedicineCategory(rs.getString("category_id"), rs.getString("category_name"));
                return new Medicine(rs.getString("id"), rs.getString("name"), category, rs.getDouble("price"), rs.getInt("stock_quantity"));
            }
        }
        return null;
    }

    public List<Medicine> listAllMedicines() throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT m.id, m.name, m.price, m.stock_quantity, c.id AS category_id, c.name AS category_name " +
                     "FROM medicines m JOIN medicine_categories c ON m.category_id=c.id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                MedicineCategory category = new MedicineCategory(rs.getString("category_id"), rs.getString("category_name"));
                medicines.add(new Medicine(rs.getString("id"), rs.getString("name"), category, rs.getDouble("price"), rs.getInt("stock_quantity")));
            }
        }
        return medicines;
    }
}

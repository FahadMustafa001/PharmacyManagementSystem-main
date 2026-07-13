package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import exceptions.DatabaseException;
import models.MedicineCategory;

public class CategoryDAO {
    
    /**
     * Get all medicine categories from database
     */
    public List<MedicineCategory> getAllCategories() throws DatabaseException {
        List<MedicineCategory> categories = new ArrayList<>();
        String sql = "SELECT id, name FROM medicine_categories ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                categories.add(new MedicineCategory(id, name));
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching categories: " + e.getMessage());
        }
        
        return categories;
    }
    
    /**
     * Get category by name (case-insensitive)
     */
    public MedicineCategory getCategoryByName(String name) throws DatabaseException {
        String sql = "SELECT id, name FROM medicine_categories WHERE UPPER(name) = UPPER(?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String id = rs.getString("id");
                String categoryName = rs.getString("name");
                return new MedicineCategory(id, categoryName);
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching category: " + e.getMessage());
        }
        
        return null; // Category not found
    }
    
    /**
     * Get category by ID
     */
    public MedicineCategory getCategoryById(String id) throws DatabaseException {
        String sql = "SELECT id, name FROM medicine_categories WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String categoryId = rs.getString("id");
                String name = rs.getString("name");
                return new MedicineCategory(categoryId, name);
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching category: " + e.getMessage());
        }
        
        return null; // Category not found
    }
    
    /**
     * Add a new category
     */
    public void addCategory(MedicineCategory category) throws DatabaseException {
        String sql = "INSERT INTO medicine_categories (id, name) VALUES (?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category.getId());
            pstmt.setString(2, category.getName());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            throw new DatabaseException("Error adding category: " + e.getMessage());
        }
    }
}

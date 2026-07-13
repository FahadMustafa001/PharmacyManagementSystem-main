package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import models.Admin;
import models.Pharmacist;
import models.User;

public class UserDAO {

    public User getUserByUsername(String username) {
        String query = "SELECT * FROM Users WHERE username = ?";
        User user = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                int id = rs.getInt("id");
                String uname = rs.getString("username");
                String pwd = rs.getString("password");

                if ("admin".equalsIgnoreCase(role)) {
                    user = new Admin(String.valueOf(id), uname, pwd);
                } else if ("pharmacist".equalsIgnoreCase(role)) {
                    user = new Pharmacist(String.valueOf(id), uname, pwd);
                } else {
                    // Unknown role: return null or extend with a generic concrete User class
                    user = null;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user;
    }
}
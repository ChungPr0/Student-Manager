package com.nhom9.studentmanager.dao;

import com.nhom9.studentmanager.database.MySqlHelper;
import com.nhom9.studentmanager.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDao {

    public Admin login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, full_name, role " +
                "FROM admins " +
                "WHERE username = ? AND password = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("full_name"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }
}

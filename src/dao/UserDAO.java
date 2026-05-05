package dao;

import config.Koneksi;
import java.sql.*;
import model.User;

public class UserDAO {

    public static User login(String username, String password) {
        User user = null;

        try {
            Connection conn = Koneksi.getConnection();

            // 🔥 CEK KONEKSI
            if (conn == null) {
                System.out.println("❌ Koneksi NULL!");
                return null;
            }

            System.out.println("✅ Koneksi OK");

            String sql = "SELECT * FROM user WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, username.trim());
            ps.setString(2, password.trim());

            System.out.println("🔎 QUERY: " + username + " | " + password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                user = new User();
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));

                System.out.println("✅ USER DITEMUKAN: " + user.getUsername());
            } else {
                System.out.println("❌ USER TIDAK DITEMUKAN");
            }

        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
        }

        return user;
    }
}
package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Koneksi {

    public static Connection getConnection() {
        try {
            String url = "jdbc:mysql://127.0.0.1:3306/sms_project?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            String user = "root";
            String password = "";

            System.out.println("Mencoba koneksi ke: " + url);

            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.println("Koneksi BERHASIL!");
            return conn;

        } catch (Exception e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            return null;
        }
    }
}
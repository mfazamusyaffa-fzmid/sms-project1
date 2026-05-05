package dao;

import model.Tugas;
import config.Koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TugasDAO {

    // 1. SELECT untuk GUI (Card List)
    public static List<Tugas> getAllTugas() {
        List<Tugas> list = new ArrayList<>();
        String sql = "SELECT id_tugas, judul, deskripsi, deadline FROM tugas";
        
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Tugas t = new Tugas();
                t.setId(rs.getInt("id_tugas")); 
                t.setJudul(rs.getString("judul"));
                t.setDeskripsi(rs.getString("deskripsi"));
                t.setDeadline(rs.getString("deadline"));
                list.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. SELECT untuk Console (Memperbaiki error di Main.java baris 212 & 218)
    public static void tampilTugas() {
        List<Tugas> list = getAllTugas();
        System.out.println("\n=== DATA TUGAS ===");
        if (list.isEmpty()) {
            System.out.println("Belum ada data tugas.");
        } else {
            for (Tugas t : list) {
                System.out.println("ID       : " + t.getId());
                System.out.println("Judul    : " + t.getJudul());
                System.out.println("Deskripsi: " + t.getDeskripsi());
                System.out.println("Deadline : " + t.getDeadline());
                System.out.println("--------------------------");
            }
        }
    }

    // 3. DELETE (Menghapus tugas berdasarkan ID)
    public static boolean deleteTugas(int id) {
    // Pastikan query menggunakan nama kolom yang benar sesuai database Anda (id_tugas)
    String sql = "DELETE FROM tugas WHERE id_tugas = ?";
    
    try (Connection conn = config.Koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setInt(1, id);
        int rowsAffected = ps.executeUpdate();
        
        // Debugging: Cetak ke console untuk memastikan apakah ada baris yang terhapus
        System.out.println("DEBUG: Menghapus ID " + id + " | Baris terhapus: " + rowsAffected);
        
        return rowsAffected > 0;
        
    } catch (SQLException e) {
        System.out.println("ERROR SQL: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

    // 4. INSERT (Menambah tugas baru)
    public static boolean insertTugas(Tugas tugas) {
        String sql = "INSERT INTO tugas (id_guru, judul, deskripsi, deadline) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, 1); // Sementara hardcode ID Guru sesuai data profil Anda
            ps.setString(2, tugas.getJudul());
            ps.setString(3, tugas.getDeskripsi());
            ps.setString(4, tugas.getDeadline());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
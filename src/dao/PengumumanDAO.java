package dao;

import config.Koneksi;
import java.sql.*;
import model.Pengumuman;

public class PengumumanDAO {

    // ================= INSERT =================
    public static boolean insertPengumuman(Pengumuman p) {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "INSERT INTO pengumuman (id_guru, judul, isi, tanggal) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, p.getIdGuru());
            ps.setString(2, p.getJudul());
            ps.setString(3, p.getIsi());
            ps.setString(4, p.getTanggal());

            int rows = ps.executeUpdate(); // 🔥 WAJIB

            System.out.println("BARIS MASUK: " + rows);

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace(); // 🔥 BIAR ERROR JELAS
            return false;
        }
    }

    // ================= SELECT (UNTUK GUI) =================
    public static ResultSet getPengumuman() {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "SELECT p.judul, p.isi, p.tanggal, g.nama " +
                         "FROM pengumuman p " +
                         "JOIN guru g ON p.id_guru = g.id_guru";

            PreparedStatement ps = conn.prepareStatement(sql);
            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
package dao;

import config.Koneksi;
import java.sql.*;
import model.Absensi;

public class AbsensiDAO {

    // ================= INSERT =================
    public static boolean insertAbsensi(Absensi a) {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "INSERT INTO absensi (id_siswa, id_guru, tanggal, status) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, a.getIdSiswa());
            ps.setInt(2, a.getIdGuru());
            ps.setString(3, a.getTanggal());
            ps.setString(4, a.getStatus());

            int rows = ps.executeUpdate(); // 🔥 WAJIB

            System.out.println("BARIS MASUK: " + rows);

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace(); // 🔥 WAJIB
            return false;
        }
    }

    // ================= SELECT (UNTUK GUI) =================
    public static ResultSet getAbsensi() {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "SELECT a.id_absensi, s.nama AS siswa, g.nama AS guru, a.tanggal, a.status " +
                         "FROM absensi a " +
                         "JOIN siswa s ON a.id_siswa = s.id_siswa " +
                         "JOIN guru g ON a.id_guru = g.id_guru";

            PreparedStatement ps = conn.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
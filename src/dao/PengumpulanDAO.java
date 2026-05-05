package dao;

import config.Koneksi;
import java.sql.*;
import model.PengumpulanTugas;

public class PengumpulanDAO {

    // ================= INSERT (KUMPUL TUGAS) =================
    public static void kumpulTugas(PengumpulanTugas p) {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "INSERT INTO pengumpulan_tugas (id_tugas, id_siswa, jawaban) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, p.getIdTugas());
            ps.setInt(2, p.getIdSiswa());
            ps.setString(3, p.getJawaban());

            ps.executeUpdate();
            System.out.println("Tugas berhasil dikumpulkan!");

        } catch (Exception e) {
            System.out.println("Error kumpulTugas: " + e.getMessage());
        }
    }

    // ================= UPDATE (EDIT JAWABAN SISWA) =================
    // Method baru agar siswa bisa memperbarui jawaban yang sudah ada
    public static void updateTugas(PengumpulanTugas p) {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "UPDATE pengumpulan_tugas SET jawaban = ? WHERE id_tugas = ? AND id_siswa = ?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, p.getJawaban());
            ps.setInt(2, p.getIdTugas());
            ps.setInt(3, p.getIdSiswa());

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Jawaban berhasil diperbarui!");
            }

        } catch (Exception e) {
            System.out.println("Error updateTugas: " + e.getMessage());
        }
    }

    // ================= SELECT (JOIN 3 TABEL) =================
    public static void tampilPengumpulan() {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "SELECT p.id_pengumpulan, t.judul, s.nama, p.jawaban, p.nilai " +
                         "FROM pengumpulan_tugas p " +
                         "JOIN tugas t ON p.id_tugas = t.id_tugas " +
                         "JOIN siswa s ON p.id_siswa = s.id_siswa";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n=== DATA PENGUMPULAN TUGAS ===");

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_pengumpulan"));
                System.out.println("Tugas: " + rs.getString("judul"));
                System.out.println("Siswa: " + rs.getString("nama"));
                System.out.println("Jawaban: " + rs.getString("jawaban"));
                System.out.println("Nilai: " + (rs.getString("nilai") == null ? "Belum dinilai" : rs.getString("nilai")));
                System.out.println("------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error tampilPengumpulan: " + e.getMessage());
        }
    }

    // ================= UPDATE (BERI NILAI OLEH GURU) =================
    public static void beriNilai(int idPengumpulan, int nilai) {
        try {
            Connection conn = Koneksi.getConnection();

            String sql = "UPDATE pengumpulan_tugas SET nilai = ? WHERE id_pengumpulan = ?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, nilai);
            ps.setInt(2, idPengumpulan);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Nilai berhasil diberikan!");
            } else {
                System.out.println("Gagal memberi nilai! ID tidak ditemukan.");
            }

        } catch (Exception e) {
            System.out.println("Error beriNilai: " + e.getMessage());
        }
    }
}
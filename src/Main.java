import dao.UserDAO;
import model.User;
import java.util.Scanner;

// TUGAS
import model.Tugas;
import dao.TugasDAO;

// PENGUMPULAN
import dao.PengumpulanDAO;

// ABSENSI
import dao.AbsensiDAO;
import model.Absensi;

// PENGUMUMAN
import dao.PengumumanDAO;
import model.Pengumuman;

// VALIDASI
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Main {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        User user = UserDAO.login(username, password);

        if (user != null) {
            System.out.println("Login berhasil sebagai: " + user.getRole());

            if (user.getRole().equalsIgnoreCase("guru")) {
                menuGuru();
            } else {
                menuSiswa();
            }

        } else {
            System.out.println("Login gagal!");
        }
    }

    // ================= MENU GURU =================
    public static void menuGuru() {
        int pilih;

        do {
            System.out.println("\n=== MENU GURU ===");
            System.out.println("1. Input Tugas");
            System.out.println("2. Input Absensi");
            System.out.println("3. Buat Pengumuman");
            System.out.println("4. Lihat Pengumpulan");
            System.out.println("5. Beri Nilai");
            System.out.println("0. Logout");
            System.out.print("Pilih: ");
            pilih = input.nextInt();

            switch (pilih) {

                // ===== TUGAS =====
                case 1:
                    input.nextLine();

                    System.out.print("Judul: ");
                    String judul = input.nextLine();

                    System.out.print("Deskripsi: ");
                    String deskripsi = input.nextLine();

                    System.out.print("Deadline: ");
                    String deadline = input.nextLine();

                    Tugas t = new Tugas();
                    t.setJudul(judul);
                    t.setDeskripsi(deskripsi);
                    t.setDeadline(deadline);

                    if (TugasDAO.insertTugas(t)) {
                        System.out.println("✅ Ntaps Tugas berhasil disimpan");
                    } else {
                        System.out.println("❌ Hayo! Gagal menyimpan");
                    }
                    break;

                // ===== ABSENSI =====
                case 2:
                    input.nextLine();

                    System.out.print("ID Siswa: ");
                    int idSiswa = input.nextInt();
                    input.nextLine();

                    String tanggal;
                    while (true) {
                        System.out.print("Tanggal (YYYY-MM-DD): ");
                        tanggal = input.nextLine();
                        try {
                            LocalDate.parse(tanggal);
                            break;
                        } catch (DateTimeParseException e) {
                            System.out.println("Format salah!");
                        }
                    }

                    String status;
                    while (true) {
                        System.out.print("Status (Hadir/Izin/Sakit/Alpha): ");
                        status = input.nextLine();

                        if (status.equalsIgnoreCase("Hadir") ||
                            status.equalsIgnoreCase("Izin") ||
                            status.equalsIgnoreCase("Sakit") ||
                            status.equalsIgnoreCase("Alpha")) {
                            break;
                        } else {
                            System.out.println("Status tidak valid!");
                        }
                    }

                    Absensi a = new Absensi();
                    a.setIdSiswa(idSiswa);
                    a.setIdGuru(1);
                    a.setTanggal(tanggal);
                    a.setStatus(status);

                    if (AbsensiDAO.insertAbsensi(a)) {
                        System.out.println("✅ Ntaps Absensi berhasil disimpan");
                    } else {
                        System.out.println("❌ Hayo! Gagal menyimpan");
                    }
                    break;

                // ===== PENGUMUMAN =====
                case 3:
                    input.nextLine();

                    System.out.print("Judul: ");
                    String judulP = input.nextLine();

                    System.out.print("Isi: ");
                    String isi = input.nextLine();

                    System.out.print("Tanggal: ");
                    String tanggalP = input.nextLine();

                    Pengumuman p = new Pengumuman();
                    p.setIdGuru(1);
                    p.setJudul(judulP);
                    p.setIsi(isi);
                    p.setTanggal(tanggalP);

                    if (PengumumanDAO.insertPengumuman(p)) {
                        System.out.println("✅ Ntaps Pengumuman berhasil disimpan");
                    } else {
                        System.out.println("❌ Hayo! Gagal menyimpan");
                    }
                    break;

                // ===== LIHAT PENGUMPULAN =====
                case 4:
                    PengumpulanDAO.tampilPengumpulan();
                    break;

                // ===== NILAI =====
                case 5:
                    System.out.print("ID Pengumpulan: ");
                    int idP = input.nextInt();

                    System.out.print("Nilai: ");
                    int nilai = input.nextInt();

                    PengumpulanDAO.beriNilai(idP, nilai);
                    break;

                case 0:
                    System.out.println("Logout...");
                    break;

                default:
                    System.out.println("Pilihan tidak valid");
            }

        } while (pilih != 0);
    }

    // ================= MENU SISWA =================
    public static void menuSiswa() {
        int pilih;

        do {
            System.out.println("\n=== MENU SISWA ===");
            System.out.println("1. Lihat Tugas");
            System.out.println("2. Kumpul Tugas");
            System.out.println("3. Lihat Absensi");
            System.out.println("4. Lihat Pengumuman");
            System.out.println("0. Logout");
            System.out.print("Pilih: ");
            pilih = input.nextInt();

            switch (pilih) {

                case 1:
                    TugasDAO.tampilTugas();
                    break;

                case 2:
                    input.nextLine();

                    TugasDAO.tampilTugas();

                    System.out.print("ID Tugas: ");
                    int idTugas = input.nextInt();
                    input.nextLine();

                    System.out.print("Jawaban: ");
                    String jawaban = input.nextLine();

                    model.PengumpulanTugas pt = new model.PengumpulanTugas();
                    pt.setIdTugas(idTugas);
                    pt.setIdSiswa(1);
                    pt.setJawaban(jawaban);

                    PengumpulanDAO.kumpulTugas(pt);
                    break;

                case 3:
                    AbsensiDAO.getAbsensi(); // tidak merah
                    break;

                case 4:
                    PengumumanDAO.getPengumuman(); // tidak merah
                    break;

                case 0:
                    System.out.println("Logout...");
                    break;

                default:
                    System.out.println("Pilihan tidak valid");
            }

        } while (pilih != 0);
    }
}
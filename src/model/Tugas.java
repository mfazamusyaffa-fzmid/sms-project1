package model;

/**
 * Class Model untuk menampung data dari tabel tugas.
 */
public class Tugas {
    private int id;
    private String judul;
    private String deskripsi;
    private String deadline;

    // Konstruktor Kosong
    public Tugas() {}

    // Konstruktor Lengkap (Opsional, untuk mempermudah pembuatan objek)
    public Tugas(int id, String judul, String deskripsi, String deadline) {
        this.id = id;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.deadline = deadline;
    }

    // --- Getter dan Setter (WAJIB ADA agar UI dan DAO bisa akses data) ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }
}
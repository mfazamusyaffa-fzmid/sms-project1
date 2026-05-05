package model;

public class Siswa extends User {

    public Siswa(String username) {
        setUsername(username);
    }

    @Override
    public void tampilMenu() {
        System.out.println("=== MENU SISWA ===");
    }
}
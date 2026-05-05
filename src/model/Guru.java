package model;

public class Guru extends User {

    public Guru(String username) {
        setUsername(username);
    }

    @Override
    public void tampilMenu() {
        System.out.println("=== MENU GURU ===");
    }
}
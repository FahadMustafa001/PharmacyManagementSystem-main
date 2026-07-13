package models;

public class Pharmacist extends User {
    public Pharmacist(String id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Pharmacist");
    }
}

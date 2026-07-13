package models;

public class BillItem {
    private Medicine medicine;
    private int quantity;
    private double price; // per unit

    public BillItem(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
        this.price = medicine.getPrice();
    }

    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotalPrice() { return price * quantity; }
}

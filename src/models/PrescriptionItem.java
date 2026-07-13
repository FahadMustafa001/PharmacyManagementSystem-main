package models;

public class PrescriptionItem {
    private Medicine medicine;
    private int quantity;
    private String dosageInstructions;

    public PrescriptionItem(Medicine medicine, int quantity, String dosageInstructions) {
        this.medicine = medicine;
        this.quantity = quantity;
        this.dosageInstructions = dosageInstructions;
    }

    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public String getDosageInstructions() { return dosageInstructions; }
}

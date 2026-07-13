package models;

public class Tablet extends Medicine {
    private String dosage;

    public Tablet(String id, String name, MedicineCategory category, double price, int stockQuantity, String dosage) {
        super(id, name, category, price, stockQuantity);
        this.dosage = dosage;
    }

    public String getDosage() { 
        return dosage; 
    }
    
    public void setDosage(String dosage) { 
        this.dosage = dosage; 
    }

    @Override
    public String toString() {
        return String.format("Tablet: %s (%s) - %s", getName(), dosage, getCategory().getName());
    }
}

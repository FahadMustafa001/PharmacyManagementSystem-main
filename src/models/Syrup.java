package models;

public class Syrup extends Medicine {
    private double volumeML;

    public Syrup(String id, String name, MedicineCategory category, double price, int stockQuantity, double volumeML) {
        super(id, name, category, price, stockQuantity);
        this.volumeML = volumeML;
    }

    public double getVolumeML() { 
        return volumeML; 
    }
    
    public void setVolumeML(double volumeML) { 
        this.volumeML = volumeML; 
    }

    @Override
    public String toString() {
        return String.format("Syrup: %s (%.0fml) - %s", getName(), volumeML, getCategory().getName());
    }
}

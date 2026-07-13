package models;

public class Stock {
    private Medicine medicine;
    private int quantity;

    public Stock(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
    }

    public Medicine getMedicine() { 
        return medicine; 
    }
    
    public void setMedicine(Medicine medicine) { 
        this.medicine = medicine; 
    }

    public int getQuantity() { 
        return quantity; 
    }
    
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
    }

    public void increaseStock(int amount) { 
        quantity += amount; 
    }
    
    public void decreaseStock(int amount) { 
        if (quantity >= amount) {
            quantity -= amount;
        } else {
            throw new IllegalArgumentException("Insufficient stock. Available: " + quantity);
        }
    }
    
    public boolean isLowStock(int threshold) {
        return quantity < threshold;
    }
}

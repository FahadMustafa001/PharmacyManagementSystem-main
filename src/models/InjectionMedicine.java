package models;

public class InjectionMedicine extends Medicine {
    private String dosage;
    private String administrationRoute;

    public InjectionMedicine(String id, String name, MedicineCategory category, double price, int stockQuantity, 
                            String dosage, String administrationRoute) {
        super(id, name, category, price, stockQuantity);
        this.dosage = dosage;
        this.administrationRoute = administrationRoute;
    }

    public String getDosage() { 
        return dosage; 
    }
    
    public void setDosage(String dosage) { 
        this.dosage = dosage; 
    }

    public String getAdministrationRoute() { 
        return administrationRoute; 
    }
    
    public void setAdministrationRoute(String administrationRoute) { 
        this.administrationRoute = administrationRoute; 
    }

    @Override
    public String toString() {
        return String.format("Injection: %s (%s) - %s - %s", getName(), dosage, administrationRoute, getCategory().getName());
    }
}

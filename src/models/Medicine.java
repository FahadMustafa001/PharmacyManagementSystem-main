package models;

public class Medicine implements ISearchable {
    private String id;
    private String name;
    private MedicineCategory category;
    private double price;
    private int stockQuantity;

    public Medicine(String id, String name, MedicineCategory category, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public MedicineCategory getCategory() { return category; }
    public void setCategory(MedicineCategory category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public void displayInfo() {
        System.out.println("Medicine ID: " + id + ", Name: " + name + ", Category: " + category.getName() +
                ", Price: " + price + ", Stock: " + stockQuantity);
    }

    @Override
    public String getSearchKey() {
        return id + " " + name + " " + category.getName();
    }

    @Override
    public boolean matchesSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String lowerQuery = query.toLowerCase();
        return id.toLowerCase().contains(lowerQuery) ||
               name.toLowerCase().contains(lowerQuery) ||
               category.getName().toLowerCase().contains(lowerQuery);
    }
}

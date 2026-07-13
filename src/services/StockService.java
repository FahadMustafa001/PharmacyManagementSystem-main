package services;

import models.Stock;
import models.Medicine;
import java.util.ArrayList;
import java.util.List;

public class StockService {
    private final List<Stock> stockList = new ArrayList<>();
    private final MedicineService medicineService;
    
    public StockService() {
        this.medicineService = new MedicineService();
    }
    
    public Stock getStock(Medicine medicine) {
        for (Stock stock : stockList) {
            if (stock.getMedicine().getId().equals(medicine.getId())) {
                return stock;
            }
        }
        // If not found, create new stock entry
        Stock newStock = new Stock(medicine, medicine.getStockQuantity());
        stockList.add(newStock);
        return newStock;
    }
    
    public void addStock(Medicine medicine, int quantity) {
        Stock stock = getStock(medicine);
        stock.increaseStock(quantity);
        // Update medicine stock quantity
        medicine.setStockQuantity(stock.getQuantity());
        medicineService.updateMedicine(medicine);
    }
    
    public void removeStock(Medicine medicine, int quantity) {
        Stock stock = getStock(medicine);
        try {
            stock.decreaseStock(quantity);
            // Update medicine stock quantity
            medicine.setStockQuantity(stock.getQuantity());
            medicineService.updateMedicine(medicine);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Insufficient stock: " + e.getMessage());
        }
    }
    
    public List<Stock> getLowStockItems(int threshold) {
        List<Stock> lowStockItems = new ArrayList<>();
        List<Medicine> allMedicines = medicineService.listAllMedicines();
        
        if (allMedicines != null) {
            for (Medicine medicine : allMedicines) {
                Stock stock = getStock(medicine);
                if (stock.isLowStock(threshold)) {
                    lowStockItems.add(stock);
                }
            }
        }
        
        return lowStockItems;
    }
    
    public List<Stock> getAllStocks() {
        List<Medicine> allMedicines = medicineService.listAllMedicines();
        List<Stock> stocks = new ArrayList<>();
        
        if (allMedicines != null) {
            for (Medicine medicine : allMedicines) {
                stocks.add(getStock(medicine));
            }
        }
        
        return stocks;
    }
}

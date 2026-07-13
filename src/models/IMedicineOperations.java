package models;

import java.util.List;

public interface IMedicineOperations {
    void addMedicine(Medicine medicine);
    void updateMedicine(Medicine medicine);
    void deleteMedicine(String medicineId);
    Medicine searchMedicine(String medicineId);
    List<Medicine> listAllMedicines();
}

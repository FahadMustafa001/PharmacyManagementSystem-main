package services;

import java.sql.SQLException;
import java.util.List;

import dao.MedicineDAO;
import exceptions.MedicineNotFoundException;
import models.IMedicineOperations;
import models.Medicine;

public class MedicineService implements IMedicineOperations {
    private final MedicineDAO medicineDAO = new MedicineDAO();

    @Override
    public void addMedicine(Medicine medicine) {
        try {
            medicineDAO.addMedicine(medicine);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateMedicine(Medicine medicine) {
        try {
            if (medicineDAO.searchMedicine(medicine.getId()) != null) {
                medicineDAO.updateMedicine(medicine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteMedicine(String id) {
        try {
            if (medicineDAO.searchMedicine(id) != null) {
                medicineDAO.deleteMedicine(id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Medicine searchMedicine(String id) {
        try {
            return medicineDAO.searchMedicine(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Medicine> listAllMedicines() {
        try {
            return medicineDAO.listAllMedicines();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Medicine getMedicine(String id) throws SQLException, MedicineNotFoundException {
        Medicine medicine = medicineDAO.searchMedicine(id);
        if (medicine == null) throw new MedicineNotFoundException("Medicine not found: " + id);
        return medicine;
    }

    public List<Medicine> getAllMedicines() throws SQLException {
        return medicineDAO.listAllMedicines();
    }
}

package services;

import java.sql.SQLException;
import java.util.List;

import dao.SupplierDAO;
import models.Supplier;

public class SupplierService {
    private SupplierDAO supplierDAO = new SupplierDAO();

    public void addSupplier(Supplier supplier) throws SQLException {
        supplierDAO.addSupplier(supplier);
    }

    public List<Supplier> getAllSuppliers() throws SQLException {
        return supplierDAO.listAllSuppliers();
    }

    public void deleteSupplier(String id) throws SQLException {
        supplierDAO.deleteSupplier(id);
    }
}

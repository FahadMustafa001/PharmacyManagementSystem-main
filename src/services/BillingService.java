package services;

import java.sql.SQLException;
import java.util.List;

import dao.BillDAO;
import models.Bill;

public class BillingService {
    private BillDAO billDAO = new BillDAO();

    public void generateBill(Bill bill) throws SQLException {
        billDAO.addBill(bill);
    }

    public List<Bill> getAllBills() throws SQLException {
        return billDAO.listAllBills();
    }

    public void deleteBill(String id) throws SQLException {
        billDAO.deleteBill(id);
    }
}

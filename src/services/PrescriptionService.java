package services;

import java.sql.SQLException;
import java.util.List;

import dao.PrescriptionDAO;
import models.Prescription;

public class PrescriptionService {
    private PrescriptionDAO prescriptionDAO = new PrescriptionDAO();

    public void createPrescription(Prescription prescription) throws SQLException {
        prescriptionDAO.addPrescription(prescription);
    }

    public List<Prescription> getAllPrescriptions() throws SQLException {
        return prescriptionDAO.listAllPrescriptions();
    }

    public void deletePrescription(String id) throws SQLException {
        prescriptionDAO.deletePrescription(id);
    }
}

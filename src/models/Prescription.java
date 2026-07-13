package models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Prescription {
    private String id;
    private Customer customer;
    private String doctorName;
    private Date date;
    private List<PrescriptionItem> items;

    public Prescription(String id, Customer customer, String doctorName, Date date) {
        this.id = id;
        this.customer = customer;
        this.doctorName = doctorName;
        this.date = date;
        this.items = new ArrayList<>();
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getDoctorName() { return doctorName; }
    public Date getDate() { return date; }
    public List<PrescriptionItem> getItems() { return items; }

    public void addItem(PrescriptionItem item) {
        items.add(item);
    }
}

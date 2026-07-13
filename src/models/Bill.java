package models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Bill {
    private String id;
    private Customer customer;
    private Date date;
    private List<BillItem> items;
    private double totalAmount;

    public Bill(String id, Customer customer, Date date) {
        this.id = id;
        this.customer = customer;
        this.date = date;
        this.items = new ArrayList<>();
        this.totalAmount = 0;
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Date getDate() { return date; }
    public List<BillItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }

    public void addItem(BillItem item) {
        items.add(item);
        totalAmount += item.getTotalPrice();
    }
}

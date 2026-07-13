package models;

public class Supplier {
    private String id;
    private String name;
    private String contactNumber;
    private String city;

    public Supplier(String id, String name, String contactNumber, String city) {
        this.id = id;
        this.name = name;
        this.contactNumber = contactNumber;
        this.city = city;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public String getCity() { return city; }
}

package models;

public class Customer {
    private String id;
    private String name;
    private String phoneNumber;
    private Address address;

    public Customer(String id, String name, String phoneNumber, Address address) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public Address getAddress() { return address; }
}

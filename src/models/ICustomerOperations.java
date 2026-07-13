package models;

import java.util.List;

public interface ICustomerOperations {
    void addCustomer(Customer customer);
    void updateCustomer(Customer customer);
    void deleteCustomer(String customerId);
    Customer searchCustomer(String customerId);
    List<Customer> listAllCustomers();
}

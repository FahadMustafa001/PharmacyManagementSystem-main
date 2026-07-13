package services;

import java.sql.SQLException;
import java.util.List;

import dao.CustomerDAO;
import exceptions.CustomerNotFoundException;
import models.Customer;
import models.ICustomerOperations;

public class CustomerService implements ICustomerOperations {
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    public void addCustomer(Customer customer) {
        try {
            customerDAO.addCustomer(customer);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateCustomer(Customer customer) {
        try {
            customerDAO.updateCustomer(customer);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteCustomer(String id) {
        try {
            customerDAO.deleteCustomer(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Customer searchCustomer(String id) {
        try {
            return customerDAO.searchCustomer(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Customer> listAllCustomers() {
        try {
            return customerDAO.listAllCustomers();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Customer getCustomer(String id) throws SQLException, CustomerNotFoundException {
        Customer customer = customerDAO.searchCustomer(id);
        if (customer == null) throw new CustomerNotFoundException("Customer not found: " + id);
        return customer;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.listAllCustomers();
    }
}

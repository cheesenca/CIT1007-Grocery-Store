package com.grocery.app.controller.impl;

import com.grocery.app.controller.CustomerController;
import com.grocery.app.dbAccess.CustomerDBAccess;
import com.grocery.app.model.Customer;
import java.sql.SQLException;
import java.util.ArrayList;

public class CustomerImpl implements CustomerController {
    
    private final CustomerDBAccess dbAccess = new CustomerDBAccess();

    private void validate(Customer c) {
        if (c.getId() == null || c.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }
        if (c.getId().length() > 6) {
            throw new IllegalArgumentException("Customer ID cannot exceed 6 characters");
        }
        if (c.getName() == null || c.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
        }
        if (c.getSalary() < 0) {
            throw new IllegalArgumentException("Customer salary cannot be negative");
        }
    }

    @Override 
    public boolean addCustomer(Customer customer) throws SQLException {
        validate(customer);
        return dbAccess.add(customer);
    }

    @Override
    public boolean updateCustomer(Customer customer) throws SQLException {
        validate(customer);
        return dbAccess.update(customer);
    }

    @Override
    public boolean deleteCustomer(String id) throws SQLException {
        if (dbAccess.hasOrders(id)) {
            throw new IllegalArgumentException("Cannot delete customer with existing orders");
        }
        return dbAccess.delete(id);
    }

    @Override
    public Customer searchCustomer(String id) throws SQLException {
        return dbAccess.search(id);
    }

    @Override
    public ArrayList<Customer> getAllCustomers() throws SQLException {
        return dbAccess.getAll();
    }
}
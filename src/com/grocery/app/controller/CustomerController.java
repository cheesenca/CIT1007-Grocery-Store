package com.grocery.app.controller;

import com.grocery.app.model.Customer;
import java.sql.SQLException;
import java.util.ArrayList;

public interface CustomerController {
    boolean addCustomer(Customer customer) throws SQLException;

    boolean updateCustomer(Customer customer) throws SQLException;

    boolean deleteCustomer(String id) throws SQLException;

    Customer searchCustomer(String id) throws SQLException;

    ArrayList<Customer> getAllCustomers() throws SQLException;
}
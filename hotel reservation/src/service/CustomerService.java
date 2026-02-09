package service;

import model.Customer;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CustomerService {

    private static CustomerService serviceInstance;

    private final Map<String, Customer> customers = new HashMap<>();

    private CustomerService() {}


    public static CustomerService getInstance() {
        if (serviceInstance == null) {
            serviceInstance = new CustomerService();
        }
        return serviceInstance;
    }

    // Add a customer with validation
    public void addCustomer(String email, String firstName, String lastName) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        if (customers.containsKey(email)) {
            System.out.println("Customer with this email already exists: " + email);
            return;
        }
        Customer customer = new Customer(firstName, lastName, email);
        customers.put(email, customer);
    }


    public Customer getCustomer(String customerEmail) {
        if (!customers.containsKey(customerEmail)) {
            System.out.println("No customer found with email: " + customerEmail);
            return null;
        }
        return customers.get(customerEmail);
    }

    public Collection<Customer> getAllCustomers() {
        return Collections.unmodifiableCollection(customers.values());
    }
}

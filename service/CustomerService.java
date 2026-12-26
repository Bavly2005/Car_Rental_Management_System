package carrentalsystem.service;

import carrentalsystem.model.Customer;
import carrentalsystem.singleton.InMemoryDataStore;
import java.util.ArrayList;

/**
 * CustomerService contains the business logic for customers: validating
 * customer data, adding customers, and finding customers.
 */
public class CustomerService {

    private InMemoryDataStore dataStore;   // the shared Singleton data store

    public CustomerService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    /**
     * Checks the customer data without storing anything.
     * (It is public so the rental screen can check the data BEFORE the payment.)
     *
     * Rules:
     *  - name: 2 to 50 letters (spaces, dots, apostrophes and hyphens are allowed)
     *  - phone: 7 to 20 characters made of digits, spaces, + - ( )
     *  - license number: 4 to 20 letters/digits/hyphens
     *
     * @throws IllegalArgumentException with a clear message if something is wrong
     */
    public void validateCustomerData(String name, String phone, String licenseNumber) {
        String cleanName = (name == null) ? "" : name.trim();
        String cleanPhone = (phone == null) ? "" : phone.trim();
        String cleanLicense = (licenseNumber == null) ? "" : licenseNumber.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (!cleanName.matches("[\\p{L} .'-]{2,50}")) {
            throw new IllegalArgumentException(
                    "Customer name must be 2-50 characters and contain only letters and spaces.");
        }
        if (cleanPhone.isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        if (!cleanPhone.matches("[\\p{N}+\\-() ]{7,20}")) {
            throw new IllegalArgumentException(
                    "Phone number must be 7-20 characters and contain only digits, spaces, + - ( ).");
        }
        if (cleanLicense.isEmpty()) {
            throw new IllegalArgumentException("License number cannot be empty.");
        }
        if (!cleanLicense.matches("[\\p{L}\\p{N}-]{4,20}")) {
            throw new IllegalArgumentException(
                    "License number must be 4-20 characters (letters, digits or hyphen).");
        }
    }

    /**
     * Adds a NEW customer. Fails if the data is invalid or if a customer with
     * the same license number already exists.
     */
    public Customer addCustomer(String name, String phone, String licenseNumber) {
        validateCustomerData(name, phone, licenseNumber);

        String cleanLicense = licenseNumber.trim();
        if (findCustomerByLicenseNumber(cleanLicense) != null) {
            throw new IllegalArgumentException(
                    "A customer with license number " + cleanLicense + " already exists.");
        }

        Customer customer = new Customer(dataStore.generateCustomerId(),
                name.trim(), phone.trim(), cleanLicense);
        dataStore.getCustomers().add(customer);
        return customer;
    }

    /**
     * Returns the existing customer with this license number, or creates a new
     * customer if there is none. The rental screen uses this method so the
     * customer is added automatically on the first rental.
     */
    public Customer findOrCreateCustomer(String name, String phone, String licenseNumber) {
        validateCustomerData(name, phone, licenseNumber);

        Customer existing = findCustomerByLicenseNumber(licenseNumber.trim());
        if (existing != null) {
            return existing;
        }
        return addCustomer(name, phone, licenseNumber);
    }

    /** Returns a list with all customers. */
    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<>(dataStore.getCustomers());
    }

    /** Finds a customer by license number (ignores upper/lower case). Returns null if not found. */
    public Customer findCustomerByLicenseNumber(String licenseNumber) {
        if (licenseNumber == null) {
            return null;
        }
        String wanted = licenseNumber.trim();
        for (Customer customer : dataStore.getCustomers()) {
            if (customer.getLicenseNumber().equalsIgnoreCase(wanted)) {
                return customer;
            }
        }
        return null;
    }

    /** Finds a customer by id. Returns null if not found. */
    public Customer findCustomerById(int id) {
        for (Customer customer : dataStore.getCustomers()) {
            if (customer.getId() == id) {
                return customer;
            }
        }
        return null;
    }
}

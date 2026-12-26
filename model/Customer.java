package carrentalsystem.model;

/**
 * Customer stores the personal data of a person who rents cars.
 * The license number is used to recognise a returning customer.
 */
public class Customer {

    private int id;                 // unique number of the customer
    private String name;            // full name
    private String phone;           // phone number
    private String licenseNumber;   // driving license number (unique per customer)

    public Customer(int id, String name, String phone, String licenseNumber) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    @Override
    public String toString() {
        return name + " (License: " + licenseNumber + ")";
    }
}

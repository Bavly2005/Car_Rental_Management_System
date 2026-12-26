package carrentalsystem.model;

import carrentalsystem.prototype.RentalTemplate;

/**
 * Rental is the record of one car rented by one customer.
 *
 * It stores who rented which car, for how many days, the final price and
 * the rental package (RentalTemplate copy) that was used. While the car is
 * still with the customer the rental is "active"; when the car is returned
 * the rental becomes inactive.
 */
public class Rental {

    private int id;                              // unique number of the rental
    private Customer customer;                   // who rents the car
    private Car car;                             // which car is rented
    private int rentalDays;                      // number of days
    private double totalPrice;                   // final price (base + insurance + GPS)
    private RentalTemplate selectedTemplate;     // the COPY of the package used for this rental
    private boolean isActive;                    // true = car not returned yet

    /** A new rental is always active. */
    public Rental(int id, Customer customer, Car car, int rentalDays,
                  double totalPrice, RentalTemplate selectedTemplate) {
        this.id = id;
        this.customer = customer;
        this.car = car;
        this.rentalDays = rentalDays;
        this.totalPrice = totalPrice;
        this.selectedTemplate = selectedTemplate;
        this.isActive = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public void setRentalDays(int rentalDays) {
        this.rentalDays = rentalDays;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public RentalTemplate getSelectedTemplate() {
        return selectedTemplate;
    }

    public void setSelectedTemplate(RentalTemplate selectedTemplate) {
        this.selectedTemplate = selectedTemplate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }
}

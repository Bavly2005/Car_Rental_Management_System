package carrentalsystem.decorator;

import carrentalsystem.model.Car;
import java.util.Locale;

/**
 * DESIGN PATTERN 4: DECORATOR - the "Concrete Component".
 *
 * BaseRentalCost calculates the basic price: daily price x number of days.
 * Decorators wrap around this object to add optional fees.
 */
public class BaseRentalCost implements RentalCost {

    private Car car;
    private int rentalDays;

    public BaseRentalCost(Car car, int rentalDays) {
        if (car == null) {
            throw new IllegalArgumentException("Car must not be null.");
        }
        if (rentalDays < 1) {
            throw new IllegalArgumentException("Rental days must be at least 1.");
        }
        this.car = car;
        this.rentalDays = rentalDays;
    }

    @Override
    public double calculateTotal() {
        return car.getDailyPrice() * rentalDays;
    }

    @Override
    public String getDescription() {
        return String.format(Locale.US, "Base rental: %s %s, %d day(s) x $%.2f = $%.2f",
                car.getBrand(), car.getModel(), rentalDays, car.getDailyPrice(), calculateTotal());
    }
}

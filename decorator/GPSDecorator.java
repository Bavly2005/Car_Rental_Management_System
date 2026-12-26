package carrentalsystem.decorator;

import java.util.Locale;

/**
 * DESIGN PATTERN 4: DECORATOR - a "Concrete Decorator".
 *
 * Adds a flat GPS fee on top of the wrapped rental cost.
 */
public class GPSDecorator extends RentalCostDecorator {

    /** Standard GPS fee per rental (also used by the GUI to show the price). */
    public static final double DEFAULT_FEE = 10.00;

    private double gpsFee;

    public GPSDecorator(RentalCost wrappedCost, double gpsFee) {
        super(wrappedCost);
        if (Double.isNaN(gpsFee) || gpsFee < 0) {
            throw new IllegalArgumentException("GPS fee must not be negative.");
        }
        this.gpsFee = gpsFee;
    }

    public double getGpsFee() {
        return gpsFee;
    }

    @Override
    public double calculateTotal() {
        // price of the wrapped object + our own fee
        return wrappedCost.calculateTotal() + gpsFee;
    }

    @Override
    public String getDescription() {
        return wrappedCost.getDescription()
                + String.format(Locale.US, " + GPS ($%.2f)", gpsFee);
    }
}

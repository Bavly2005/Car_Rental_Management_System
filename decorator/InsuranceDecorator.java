package carrentalsystem.decorator;

import java.util.Locale;

/**
 * DESIGN PATTERN 4: DECORATOR - a "Concrete Decorator".
 *
 * Adds a flat insurance fee on top of the wrapped rental cost.
 */
public class InsuranceDecorator extends RentalCostDecorator {

    /** Standard insurance fee per rental (also used by the GUI to show the price). */
    public static final double DEFAULT_FEE = 25.00;

    private double insuranceFee;

    public InsuranceDecorator(RentalCost wrappedCost, double insuranceFee) {
        super(wrappedCost);
        if (Double.isNaN(insuranceFee) || insuranceFee < 0) {
            throw new IllegalArgumentException("Insurance fee must not be negative.");
        }
        this.insuranceFee = insuranceFee;
    }

    public double getInsuranceFee() {
        return insuranceFee;
    }

    @Override
    public double calculateTotal() {
        // price of the wrapped object + our own fee
        return wrappedCost.calculateTotal() + insuranceFee;
    }

    @Override
    public String getDescription() {
        return wrappedCost.getDescription()
                + String.format(Locale.US, " + Insurance ($%.2f)", insuranceFee);
    }
}

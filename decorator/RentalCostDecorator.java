package carrentalsystem.decorator;

/**
 * DESIGN PATTERN 4: DECORATOR - the abstract "Decorator".
 *
 * A decorator IS a RentalCost (it implements the interface) and also HAS a
 * RentalCost (the object it wraps). By default it just passes every call to
 * the wrapped object; the concrete decorators (Insurance, GPS) override the
 * methods to add something.
 *
 * Because decorators wrap any RentalCost, they can be stacked in any order
 * and in any combination.
 */
public abstract class RentalCostDecorator implements RentalCost {

    /** The cost object that is being decorated (the "inner" object). */
    protected RentalCost wrappedCost;

    public RentalCostDecorator(RentalCost wrappedCost) {
        if (wrappedCost == null) {
            throw new IllegalArgumentException("The wrapped cost must not be null.");
        }
        this.wrappedCost = wrappedCost;
    }

    @Override
    public double calculateTotal() {
        return wrappedCost.calculateTotal();
    }

    @Override
    public String getDescription() {
        return wrappedCost.getDescription();
    }
}

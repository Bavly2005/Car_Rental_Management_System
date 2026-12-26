package carrentalsystem.decorator;

/**
 * DESIGN PATTERN 4: DECORATOR - the "Component" interface.
 *
 * Everything that can calculate a rental price implements this interface:
 * the basic price (BaseRentalCost) and every extra (Insurance, GPS).
 */
public interface RentalCost {

    /** Returns the total price including all extras added so far. */
    double calculateTotal();

    /** Returns a text that explains how the price is built. */
    String getDescription();
}

package carrentalsystem.prototype;

/**
 * DESIGN PATTERN 5: PROTOTYPE - the "Prototype" interface.
 *
 * Any object that can produce an independent copy of itself implements this
 * interface. The copy has the same values but is a different object in memory.
 */
public interface RentalPrototype {

    /** Creates and returns an independent copy of this object. */
    RentalPrototype copy();
}

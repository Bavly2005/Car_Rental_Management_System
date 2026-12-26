package carrentalsystem.adapter;

/**
 * DESIGN PATTERN 3: ADAPTER - the "Target" interface.
 *
 * This is the interface that OUR application wants to use for payments.
 * The rest of the program only knows PaymentProcessor and does not care
 * which payment system is really behind it.
 */
public interface PaymentProcessor {

    /**
     * Tries to take a payment.
     *
     * @param amount the amount of money to pay
     * @return true if the payment succeeded, false if it failed
     */
    boolean processPayment(double amount);
}

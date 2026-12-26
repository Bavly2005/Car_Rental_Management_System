package carrentalsystem.adapter;

/**
 * DESIGN PATTERN 3: ADAPTER - the "Adaptee".
 *
 * This class simulates an old, external payment system that we cannot (or do
 * not want to) change. Its interface does NOT match PaymentProcessor:
 *   - the method is called makeTransaction (not processPayment), and
 *   - it returns an int status code instead of true/false.
 *
 * The payment is only simulated locally. No real money or network is used.
 */
public class OldPaymentSystem {

    /** Status code: the transaction was approved. */
    public static final int SUCCESS = 0;

    /** Status code: the amount was zero, negative or not a number. */
    public static final int INVALID_AMOUNT = 1;

    /** Status code: the amount is bigger than the allowed limit, so the bank declines it. */
    public static final int DECLINED = 2;

    /** The simulated bank refuses single transactions above this amount. */
    public static final double MAX_TRANSACTION_AMOUNT = 5000.00;

    /**
     * Simulates a transaction.
     *
     * @param amount the amount to charge
     * @return SUCCESS (0), INVALID_AMOUNT (1) or DECLINED (2)
     */
    public int makeTransaction(double amount) {
        if (Double.isNaN(amount) || amount <= 0) {
            return INVALID_AMOUNT;
        }
        if (amount > MAX_TRANSACTION_AMOUNT) {
            return DECLINED;
        }
        // Console message so you can see the old system working during the demo.
        System.out.println("[OldPaymentSystem] Transaction approved for $" + amount);
        return SUCCESS;
    }
}

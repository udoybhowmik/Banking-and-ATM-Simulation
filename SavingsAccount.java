
public class SavingsAccount extends Account {
    private static final double INTEREST_RATE = 0.05; // 5% per year
    private static final double MIN_BALANCE = 500.0;  // must keep at least 500

    public SavingsAccount(String accountNumber, Customer owner, double initialBalance, int pin) {
        super(accountNumber, owner, initialBalance, pin);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public double calculateInterest() {
        // monthly interest
        return getBalance() * INTEREST_RATE / 12;
    }

    @Override
    public double getMinimumBalance() {
        return MIN_BALANCE;
    }
}

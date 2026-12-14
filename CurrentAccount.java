
public class CurrentAccount extends Account {
    private static final double OVERDRAFT_LIMIT = 5000.0; // balance can go down to -5000

    public CurrentAccount(String accountNumber, Customer owner, double initialBalance, int pin) {
        super(accountNumber, owner, initialBalance, pin);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public double calculateInterest() {
        return 0; 
    }

    @Override
    public double getMinimumBalance() {
        return -OVERDRAFT_LIMIT;
    }
}

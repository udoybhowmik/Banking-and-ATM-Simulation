import java.util.ArrayList;
import java.util.List;

public abstract class Account implements Transactable {
    private final String accountNumber;
    private final Customer owner;
    private double balance;
    private final int pin;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, Customer owner, double initialBalance, int pin) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = initialBalance;
        this.pin = pin;
        if (initialBalance > 0) {
            history.add(new Transaction("OPENING", initialBalance, balance));
        }
    }

    public abstract String getAccountType();

    public abstract double calculateInterest();

    public abstract double getMinimumBalance();

   
    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    @Override
    public synchronized double getBalance() {
        return balance;
    }

    public boolean verifyPin(int enteredPin) {
        return this.pin == enteredPin;
    }

    
    private void validateAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }
    }

    
    @Override
    public void deposit(double amount) throws InvalidAmountException {
        credit(amount, "DEPOSIT");
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        debit(amount, "WITHDRAW");
    }

    public synchronized void credit(double amount, String note) throws InvalidAmountException {
        validateAmount(amount);
        balance += amount;
        history.add(new Transaction(note, amount, balance));
    }

    public synchronized void debit(double amount, String note)
            throws InvalidAmountException, InsufficientBalanceException {
        validateAmount(amount);
        if (balance - amount < getMinimumBalance()) {
            throw new InsufficientBalanceException(
                    "Insufficient balance! Available: " + String.format("%.2f", balance)
                            + ", Minimum limit: " + String.format("%.2f", getMinimumBalance()));
        }
        balance -= amount;
        history.add(new Transaction(note, amount, balance));
    }

    public synchronized void addInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            balance += interest;
            history.add(new Transaction("INTEREST", interest, balance));
        }
    }

    public synchronized List<Transaction> getMiniStatement(int count) {
        int size = history.size();
        int from = Math.max(0, size - count);
        return new ArrayList<>(history.subList(from, size));
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Owner: %s | Balance: %.2f",
                getAccountType(), accountNumber, owner.getName(), getBalance());
    }
}

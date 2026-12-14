import java.util.LinkedHashMap;
import java.util.Map;

public class Bank {
    private final String bankName;
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private int customerCounter = 100;
    private int accountCounter = 1000;

    public Bank(String bankName) {
        this.bankName = bankName;
    }

    public String getBankName() {
        return bankName;
    }

    public Customer createCustomer(String name, String phone) {
        customerCounter++;
        return new Customer("C" + customerCounter, name, phone);
    }

    public synchronized Account openAccount(String type, Customer customer, double initialBalance, int pin) {
        accountCounter++;
        String accNo = "ACC" + accountCounter;
        Account account;
        if (type.equalsIgnoreCase("SAVINGS")) {
            account = new SavingsAccount(accNo, customer, initialBalance, pin);
        } else if (type.equalsIgnoreCase("CURRENT")) {
            account = new CurrentAccount(accNo, customer, initialBalance, pin);
        } else {
            throw new IllegalArgumentException("Unknown account type: " + type);
        }
        accounts.put(accNo, account);
        return account;
    }

    public synchronized Account findAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accounts.get(accountNumber.toUpperCase());
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }

    public synchronized void transfer(String fromNo, String toNo, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (fromNo.equalsIgnoreCase(toNo)) {
            throw new InvalidAmountException("Cannot transfer to the same account");
        }
        Account from = findAccount(fromNo);
        Account to = findAccount(toNo);
        from.debit(amount, "TRANSFER OUT");
        to.credit(amount, "TRANSFER IN");
    }

    public synchronized void showAllAccounts() {
        System.out.println("\n===== " + bankName + " - All Accounts =====");
        for (Account a : accounts.values()) {
            System.out.println(a);
        }
    }
}

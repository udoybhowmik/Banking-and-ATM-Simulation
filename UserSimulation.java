
public class UserSimulation implements Runnable {
    private final Account account;
    private final String userName;
    private final int rounds;

    public UserSimulation(Account account, String userName, int rounds) {
        this.account = account;
        this.userName = userName;
        this.rounds = rounds;
    }

    @Override
    public void run() {
        for (int i = 1; i <= rounds; i++) {
            try {
                account.deposit(100);
                System.out.println(userName + " -> Deposit 100  | Balance: " + String.format("%.2f", account.getBalance()));
                Thread.sleep((long) (Math.random() * 50));
                account.withdraw(100);
                System.out.println(userName + " -> Withdraw 100 | Balance: " + String.format("%.2f", account.getBalance()));
                Thread.sleep((long) (Math.random() * 50));
            } catch (InvalidAmountException | InsufficientBalanceException e) {
                System.out.println(userName + " -> Error: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}

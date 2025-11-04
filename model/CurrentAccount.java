package model;

public class CurrentAccount extends Account {
    private static final double OVERDRAFT_LIMIT = 10000.0;

    public CurrentAccount(Customer customer, double initialBalance) {
        super(customer, initialBalance);
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        addTransaction(new Transaction(getAccountNumber(), "DEPOSIT", amount));
    }

    @Override
    public void withdraw(double amount) {
        if (balance - amount >= -OVERDRAFT_LIMIT) {
            balance -= amount;
            addTransaction(new Transaction(getAccountNumber(), "WITHDRAW", amount));
        } else {
            System.out.println("Withdrawal denied! Overdraft limit exceeded.");
        }
    }
}

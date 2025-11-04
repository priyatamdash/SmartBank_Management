package model;



public class SavingAccount extends Account {
    private static final double MIN_BALANCE = 1000.0;

    public SavingAccount(Customer customer, double initialBalance) {
        super(customer, initialBalance);
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        addTransaction(new Transaction(getAccountNumber(), "DEPOSIT", amount));
    }

    @Override
    public void withdraw(double amount) {
        if (balance - amount >= MIN_BALANCE) {
            balance -= amount;
            addTransaction(new Transaction(getAccountNumber(), "WITHDRAW", amount));
        } else {
            System.out.println("Withdrawal denied! Minimum balance of " + MIN_BALANCE + " required.");
        }
    }
}

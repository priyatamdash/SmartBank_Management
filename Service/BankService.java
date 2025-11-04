package Service;

import model.Account;
import model.Customer;
import model.Transaction;

public abstract class BankService {

    // Abstract methods (must be implemented by subclasses)
    public abstract Account openAccount(Customer customer, String accountType, double initialDeposit);
    public abstract void closeAccount(String accountNumber) throws Exception;
    public abstract void processLoan(Customer customer, double loanAmount);

    // Concrete method (common to all banks)
    public void generateStatement(Account account) {
        System.out.println("Account Statement for Account No: " + account.getAccountNumber());
        for (Transaction t : account.getTransactions()) {
            System.out.println(t);
        }
    }
    
}

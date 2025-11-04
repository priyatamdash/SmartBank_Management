// Service/BankServiceImpl.java
package Service;


import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import exceptions.InsufficientBalanceException;
import exceptions.InvalidAccountException;

public class BankServiceImpl extends BankService implements KYCVerification, LoanEligible {

    // In-memory storage
    private final List<Customer> customers = new ArrayList<>();
    private final List<Account> accounts  = new ArrayList<>();

    /* ===================== Reports: Nested static class ===================== */
    public static class BankAudit {
        public static void dailyReport(List<Customer> customers, List<Account> accounts) {
            System.out.println("\n=== Daily Audit Report ===");
            System.out.println("Total Customers: " + customers.size());
            System.out.println("Total Accounts : " + accounts.size());
            System.out.println("-- Accounts & Balances --");
            for (Account a : accounts) {
                System.out.printf("%s | %s | Balance: %.2f%n",
                        a.getAccountNumber(),
                        a.getCustomer().getName(),
                        a.getBalance());
            }
        }
    }

    /* ===================== Customer Management ===================== */
    public Customer registerCustomer(String id, String name, String email, String phone, String address, boolean kycVerified) {
        Customer c = new Customer(id, name, email, phone, address);
        c.setKycVerified(kycVerified);
        customers.add(c);
        System.out.println("✅ Customer registered: " + name + " | KYC: " + (kycVerified ? "Yes" : "No"));
        return c;
    }

    public void updateCustomer(String customerId, String email, String phone, String address, Boolean kycVerified) {
        Customer c = findCustomer(customerId);
        if (email  != null) c.setEmail(email);
        if (phone  != null) c.setPhoneNumber(phone);
        if (address!= null) c.setAddress(address);
        if (kycVerified != null) c.setKycVerified(kycVerified);
        System.out.println("✅ Customer updated: " + c.getName());
    }

    public void viewCustomerProfile(String customerId) {
        Customer c = findCustomer(customerId);
        c.displayProfile();
    }

    /* ===================== Account Management (abstract methods) ===================== */
    @Override
    public Account openAccount(Customer customer, String accountType, double initialDeposit) {
        if (!verifyKYC(customer)) {
            System.out.println("❌ KYC not verified. Cannot open account.");
            return null;
        }

        Account account;
        if ("savings".equalsIgnoreCase(accountType)) {
            account = new SavingAccount(customer, initialDeposit); // your class name
        } else if ("current".equalsIgnoreCase(accountType)) {
            account = new CurrentAccount(customer, initialDeposit);
        } else {
            throw new IllegalArgumentException("Invalid account type: " + accountType);
        }

        accounts.add(account);
        System.out.println("✅ Opened " + accountType + " account: " + account.getAccountNumber());
        return account;
    }

    @Override
    public void closeAccount(String accountNumber) {
        Account acc = findAccount(accountNumber);
        accounts.remove(acc);
        System.out.println("✅ Closed account: " + accountNumber);
    }

    public void viewAccountDetails(String accountNumber) {
        Account a = findAccount(accountNumber);
        System.out.println("\n--- Account Details ---");
        System.out.println("Account No : " + a.getAccountNumber());
        System.out.println("Customer   : " + a.getCustomer().getName());
        System.out.printf ("Balance    : %.2f%n", a.getBalance());
        // If your Account has an overridable display method, call it here.
        // a.displayAccountDetails();  // optional if you added it.
    }

    /* ===================== Transaction Operations ===================== */
    // Overloaded deposit (requirement: overloading)
    public void deposit(String accountNumber, double amount) {
        Account a = findAccount(accountNumber);
        a.deposit(amount);
        System.out.printf("✅ Deposited %.2f into %s%n", amount, accountNumber);
    }

    public void deposit(String accountNumber, double amount, String mode) {
        Account a = findAccount(accountNumber);
        a.deposit(amount); // your Account handles transaction record; we print mode
        System.out.printf("✅ Deposited %.2f into %s via %s%n", amount, accountNumber, mode.toUpperCase());
    }

    public void withdraw(String accountNumber, double amount) throws InsufficientBalanceException {
        Account a = findAccount(accountNumber);
        a.withdraw(amount); // subclasses enforce rules
        System.out.printf("✅ Withdrawn %.2f from %s%n", amount, accountNumber);
    }

    public void transfer(String fromAcc, String toAcc, double amount) {
        Account src = findAccount(fromAcc);
        Account dst = findAccount(toAcc);

        src.withdraw(amount);
        dst.deposit(amount);

        System.out.printf("✅ Transferred %.2f from %s to %s%n", amount, fromAcc, toAcc);
        // If you want an explicit TRANSFER transaction, you can also add one to both accounts here.
    }

    public void viewTransactionHistory(String accountNumber) {
        Account a = findAccount(accountNumber);
        System.out.println("\n📜 Transaction History for " + accountNumber + ":");
        for (Transaction t : a.getTransactions()) {
            System.out.println(t);
        }
    }

    /* ===================== Loan Services ===================== */
    @Override
    public void processLoan(Customer customer, double loanAmount) {
        if (!verifyKYC(customer)) {
            System.out.println("❌ Loan cannot be processed without KYC.");
            return;
        }
        if (checkLoanEligibility(customer, loanAmount)) {
            System.out.println("✅ Loan approved for " + customer.getName() + " | Amount: " + loanAmount);
        } else {
            System.out.println("❌ Loan rejected for " + customer.getName());
        }
    }

    @Override
    public boolean verifyKYC(Customer customer) {
        return customer.isKycVerified();
    }

    @Override
    public boolean checkLoanEligibility(Customer customer, double loanAmount) {
        // Keep it simple for console prototype: if KYC is true and loanAmount <= 10x (any) active balance
        double totalBalance = accounts.stream()
                .filter(a -> a.getCustomer().equals(customer))
                .mapToDouble(Account::getBalance)
                .sum();
        return totalBalance * 10 >= loanAmount;
    }

    /* ===================== Reports & Audit ===================== */
    public void listAllCustomers() {
        System.out.println("\n-- Customers --");
        for (Customer c : customers) {
            System.out.println(c.getCustomerId() + " | " + c.getName());
        }
    }

    public void listAllAccounts() {
        BankAudit.dailyReport(customers, accounts);
    }

    /* ===================== Helpers ===================== */
    private Customer findCustomer(String customerId) {
        Optional<Customer> opt = customers.stream()
                .filter(c -> c.getCustomerId().equals(customerId))
                .findFirst();
        if (opt.isEmpty()) throw new RuntimeException("Customer not found: " + customerId);
        return opt.get();
    }

    private Account findAccount(String accountNumber) {
        return accounts.stream()
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new InvalidAccountException("Account not found: " + accountNumber));
    }
}

package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private static int accountCounter = 1000; // unique ID generator
    private String accountNumber;
    protected double balance;
    private Customer customer;
    private List<Transaction> transactions;

    public Account(Customer customer, double initialBalance) {
        this.accountNumber = "ACC" + (++accountCounter);
        this.balance = initialBalance;
        this.customer = customer;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }

    // abstract behaviors to be defined in subclasses
    public abstract void deposit(double amount);
    public abstract void withdraw(double amount);
}


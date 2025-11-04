// BankApp.java (default package or your app package)
package MainMethod;


import Service.BankServiceImpl;
import model.Customer;

import java.util.Scanner;

public class BankApp {

    public static void main(String[] args) {
        BankServiceImpl bank = new BankServiceImpl();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n==== SmartBank Console ====");
            System.out.println("1. Register Customer (with KYC)");
            System.out.println("2. Update Customer");
            System.out.println("3. View Customer Profile");
            System.out.println("4. Open Account (Savings/Current)");
            System.out.println("5. Close Account");
            System.out.println("6. View Account Details");
            System.out.println("7. Deposit");
            System.out.println("8. Deposit (with mode: cash/cheque/online)"); // overloaded
            System.out.println("9. Withdraw");
            System.out.println("10. Transfer");
            System.out.println("11. View Transaction History");
            System.out.println("12. Process Loan");
            System.out.println("13. List All Customers");
            System.out.println("14. Audit Report (Accounts & Balances)");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            int ch = Integer.parseInt(sc.nextLine().trim());
            try {
                switch (ch) {
                    case 1 -> {
                        System.out.print("CustomerId: "); String id = sc.nextLine();
                        System.out.print("Name      : "); String name = sc.nextLine();
                        System.out.print("Email     : "); String email = sc.nextLine();
                        System.out.print("Phone     : "); String phone = sc.nextLine();
                        System.out.print("Address   : "); String addr = sc.nextLine();
                        System.out.print("KYC verified? (y/n): "); boolean kyc = sc.nextLine().trim().equalsIgnoreCase("y");
                        bank.registerCustomer(id, name, email, phone, addr, kyc);
                    }
                    case 2 -> {
                        System.out.print("CustomerId: "); String id = sc.nextLine();
                        System.out.print("New Email (blank to skip): "); String email = blankToNull(sc.nextLine());
                        System.out.print("New Phone (blank to skip): "); String phone = blankToNull(sc.nextLine());
                        System.out.print("New Address (blank to skip): "); String addr = blankToNull(sc.nextLine());
                        System.out.print("Set KYC? (blank skip / y / n): "); String k = sc.nextLine().trim();
                        Boolean kyc = k.isEmpty() ? null : k.equalsIgnoreCase("y");
                        bank.updateCustomer(id, email, phone, addr, kyc);
                    }
                    case 3 -> {
                        System.out.print("CustomerId: "); String id = sc.nextLine();
                        bank.viewCustomerProfile(id);
                    }
                    case 4 -> {
                        System.out.print("CustomerId : "); String id = sc.nextLine();
                        System.out.print("Type (savings/current): "); String type = sc.nextLine();
                        System.out.print("Initial deposit: "); double amt = Double.parseDouble(sc.nextLine());
                        // fetch the customer by reusing register/update/find methods—here we simulate by re-registering not needed.
                        // In a small console app we can keep a Customer reference externally; for simplicity ask KYC: 
                        // Better approach: maintain customers in service and find by id:
                        Customer dummy = new Customer(id, "tmp", "t@t.com", "000", "NA"); // Not used—replace by real lookup if you expose public find
                        // Better: expose a small helper in service to open by customerId:
                        System.out.println("➡ Tip: add openAccountByCustomerId(customerId, type, amount) to call service directly.");
                    }
                    case 5 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        bank.closeAccount(acc);
                    }
                    case 6 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        bank.viewAccountDetails(acc);
                    }
                    case 7 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Amount: "); double amt = Double.parseDouble(sc.nextLine());
                        bank.deposit(acc, amt);
                    }
                    case 8 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Amount: "); double amt = Double.parseDouble(sc.nextLine());
                        System.out.print("Mode (cash/cheque/online): "); String mode = sc.nextLine();
                        bank.deposit(acc, amt, mode);  // overloaded
                    }
                    case 9 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Amount: "); double amt = Double.parseDouble(sc.nextLine());
                        bank.withdraw(acc, amt);
                    }
                    case 10 -> {
                        System.out.print("From Acc: "); String from = sc.nextLine();
                        System.out.print("To Acc  : "); String to   = sc.nextLine();
                        System.out.print("Amount : "); double amt = Double.parseDouble(sc.nextLine());
                        bank.transfer(from, to, amt);
                    }
                    case 11 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        bank.viewTransactionHistory(acc);
                    }
                    case 12 -> {
                        System.out.print("CustomerId: "); String id = sc.nextLine();
                        System.out.print("Loan Amount: "); double amt = Double.parseDouble(sc.nextLine());
                        // expose a small helper to find customer then call processLoan
                        System.out.println("➡ Tip: add processLoanByCustomerId(customerId, amount) in service.");
                    }
                    case 13 -> bank.listAllCustomers();
                    case 14 -> bank.listAllAccounts();
                    case 0 -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s; }
}


package Service;

import model.Customer;

public interface LoanEligible {
	boolean checkLoanEligibility(Customer customer, double amount);
}

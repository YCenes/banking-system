package banking;

import java.math.BigDecimal;

public abstract class BankAccount {

    private final String accountNumber;
    private final Customer customer;
    private BigDecimal balance = BigDecimal.ZERO;

    BankAccount(String accountNumber, Customer customer) {
        this.accountNumber = accountNumber;
        this.customer = customer;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
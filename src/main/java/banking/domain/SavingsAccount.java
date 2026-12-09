package banking.domain;

import java.math.BigDecimal;

public final class SavingsAccount extends BankAccount {

    SavingsAccount(String accountNumber, Customer customer) {
        super(accountNumber, customer);
    }

    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100.00");
    private static final BigDecimal MONTHLY_INTEREST_RATE = new BigDecimal("0.02");

    @Override
    protected BigDecimal minimumBalanceAfterWithdrawal() {
        return MINIMUM_BALANCE;
    }

    @Override
    protected BigDecimal monthlyInterestRate() {
        return MONTHLY_INTEREST_RATE;
    }
}

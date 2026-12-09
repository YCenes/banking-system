package banking.domain;

import java.math.BigDecimal;

public final class CheckingAccount extends BankAccount {

    private static final BigDecimal MONTHLY_INTEREST_RATE = new BigDecimal("0.005");

    CheckingAccount(String accountNumber, Customer customer) {
        super(accountNumber, customer);
    }

    @Override
    protected BigDecimal minimumBalanceAfterWithdrawal() {
        return BigDecimal.ZERO;
    }

    @Override
    protected BigDecimal monthlyInterestRate() {
        return MONTHLY_INTEREST_RATE;
    }
}

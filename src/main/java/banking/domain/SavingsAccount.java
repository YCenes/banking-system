package banking.domain;

import java.math.BigDecimal;

public final class SavingsAccount extends BankAccount {

    SavingsAccount(String accountNumber, Customer customer) {
        super(accountNumber, customer);
    }

    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100.00");

    @Override
    protected BigDecimal minimumBalanceAfterWithdrawal() {
        return MINIMUM_BALANCE;
    }
}

package banking.domain;

import java.math.BigDecimal;

public final class CheckingAccount extends BankAccount {

    CheckingAccount(String accountNumber, Customer customer) {
        super(accountNumber, customer);
    }

    @Override
    protected BigDecimal minimumBalanceAfterWithdrawal() {
        return BigDecimal.ZERO;
    }
}

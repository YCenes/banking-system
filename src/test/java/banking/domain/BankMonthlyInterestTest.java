package banking.domain;

import banking.domain.exception.AccountNotFoundException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankMonthlyInterestTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 31);

    private final Bank bank = new Bank();

    @Test
    void appliesInterestToRequestedAccountAndReturnsUpdatedBalance() {
        openFundedSavingsAccount();

        assertEquals(new BigDecimal("1020.00"),
                bank.applyMonthlyInterest("1001", DATE));
    }

    @Test
    void rejectsInterestForUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.applyMonthlyInterest("9999", DATE));
    }

    @Test
    void rejectsInterestTwiceInTheSameMonth() {
        openFundedSavingsAccount();
        bank.applyMonthlyInterest("1001", DATE.minusDays(1));

        assertThrows(InvalidTransactionException.class,
                () -> bank.applyMonthlyInterest("1001", DATE));
    }

    private void openFundedSavingsAccount() {
        bank.openAccount("1001", new Customer("C001", "Hamza"), AccountType.SAVINGS);
        bank.deposit("1001", new BigDecimal("1000.00"), DATE.minusDays(2));
    }
}

package banking.domain;

import banking.domain.exception.AccountNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankMoneyOperationsTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);

    private final Bank bank = new Bank();

    @Test
    void depositReturnsUpdatedBalance() {
        openCheckingAccount();

        assertEquals(new BigDecimal("50.00"),
                bank.deposit("1001", new BigDecimal("50"), DATE));
    }

    @Test
    void depositRejectsUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.deposit("9999", BigDecimal.TEN, DATE));
    }

    @Test
    void withdrawalReturnsUpdatedBalance() {
        openCheckingAccount();
        bank.deposit("1001", new BigDecimal("50"), DATE);

        assertEquals(new BigDecimal("40.00"),
                bank.withdraw("1001", BigDecimal.TEN, DATE));
    }

    @Test
    void withdrawalRejectsUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.withdraw("9999", BigDecimal.TEN, DATE));
    }

    private void openCheckingAccount() {
        bank.openAccount("1001", new Customer("C001", "Hamza"), AccountType.CHECKING);
    }
}

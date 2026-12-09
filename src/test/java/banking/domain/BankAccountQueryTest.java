package banking.domain;

import banking.domain.exception.AccountNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountQueryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);

    private final Bank bank = new Bank();

    @Test
    void returnsCurrentBalanceByAccountNumber() {
        openAccount();
        bank.deposit("1001", BigDecimal.TEN, DATE);

        assertEquals(new BigDecimal("10.00"), bank.getBalance("1001"));
    }

    @Test
    void balanceQueryRejectsUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.getBalance("9999"));
    }

    @Test
    void returnsTransactionHistoryByAccountNumber() {
        openAccount();
        bank.deposit("1001", BigDecimal.TEN, DATE);

        Transaction expected = new Transaction(
                Transaction.Type.DEPOSIT, new BigDecimal("10.00"), DATE);

        assertEquals(List.of(expected), bank.getTransactionHistory("1001"));
    }

    @Test
    void historyQueryRejectsUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.getTransactionHistory("9999"));
    }

    private void openAccount() {
        bank.openAccount("1001", new Customer("C001", "Hamza"), AccountType.CHECKING);
    }
}

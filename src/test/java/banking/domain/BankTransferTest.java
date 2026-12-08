package banking.domain;

import banking.domain.exception.AccountNotFoundException;
import banking.domain.exception.InsufficientFundsException;
import banking.domain.exception.InvalidAccountDataException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankTransferTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 8);

    private final Bank bank = new Bank();
    private BankAccount checking;
    private BankAccount savings;

    @BeforeEach
    void openAndFundAccounts() {
        Customer sender = new Customer("C001", "Hamza");
        Customer recipient = new Customer("C002", "Deniz");

        checking = bank.openAccount("1001", sender, AccountType.CHECKING);
        savings = bank.openAccount("1002", recipient, AccountType.SAVINGS);

        checking.deposit(new BigDecimal("200.00"), DATE);
        savings.deposit(new BigDecimal("150.00"), DATE);
    }

    @Test
    void transferMovesMoneyBetweenAccounts() {
        bank.transfer("1001", " 1002 ", new BigDecimal("40.50"), DATE);

        assertEquals(new BigDecimal("159.50"), checking.getBalance());
        assertEquals(new BigDecimal("190.50"), savings.getBalance());
    }

    @Test
    void transferBelowSavingsMinimumPreservesBothBalances() {
        assertThrows(InsufficientFundsException.class,
                () -> bank.transfer("1002", "1001", new BigDecimal("50.01"), DATE));

        assertEquals(new BigDecimal("150.00"), savings.getBalance());
        assertEquals(new BigDecimal("200.00"), checking.getBalance());
    }

    @Test
    void transferToUnknownAccountPreservesSourceBalance() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer("1001", "9999", BigDecimal.TEN, DATE));

        assertEquals(new BigDecimal("200.00"), checking.getBalance());
    }

    @Test
    void rejectsTransferFromUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer("9999", "1002", BigDecimal.TEN, DATE));
    }

    @Test
    void rejectsTransferToSameAccount() {
        assertThrows(InvalidTransactionException.class,
                () -> bank.transfer("1001", " 1001 ", BigDecimal.TEN, DATE));
    }

    @Test
    void rejectsZeroTransferAmount() {
        assertThrows(InvalidTransactionException.class,
                () -> bank.transfer("1001", "1002", BigDecimal.ZERO, DATE));
    }

    @Test
    void rejectsTransferWithoutDate() {
        assertThrows(InvalidTransactionException.class,
                () -> bank.transfer("1001", "1002", BigDecimal.TEN, null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejectsMissingAccountNumber(String targetNumber) {
        assertThrows(InvalidAccountDataException.class,
                () -> bank.transfer("1001", targetNumber, BigDecimal.TEN, DATE));
    }
}

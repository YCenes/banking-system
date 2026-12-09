package banking.domain;

import banking.domain.exception.AccountFrozenException;
import banking.domain.exception.AccountNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountFreezeTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);

    private final Bank bank = new Bank();
    private BankAccount source;
    private BankAccount target;

    @BeforeEach
    void openAccounts() {
        Customer customer = new Customer("C001", "Hamza");
        source = bank.openAccount("1001", customer, AccountType.CHECKING);
        target = bank.openAccount("1002", customer, AccountType.CHECKING);
        source.deposit(new BigDecimal("100.00"), DATE);
    }

    @Test
    void freezesRequestedAccount() {
        bank.freezeAccount("1001");

        assertTrue(source.isFrozen());
    }

    @Test
    void rejectsFreezingUnknownAccount() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.freezeAccount("9999"));
    }

    @Test
    void rejectsFreezingAccountTwice() {
        bank.freezeAccount("1001");

        assertThrows(AccountFrozenException.class,
                () -> bank.freezeAccount("1001"));
    }

    @Test
    void frozenAccountRejectsDeposit() {
        bank.freezeAccount("1001");

        assertThrows(AccountFrozenException.class,
                () -> source.deposit(BigDecimal.TEN, DATE));
    }

    @Test
    void frozenAccountRejectsWithdrawal() {
        bank.freezeAccount("1001");

        assertThrows(AccountFrozenException.class,
                () -> source.withdraw(BigDecimal.TEN, DATE));
    }

    @Test
    void frozenAccountRejectsMonthlyInterest() {
        bank.freezeAccount("1001");

        assertThrows(AccountFrozenException.class,
                () -> source.applyMonthlyInterest(DATE));
    }

    @Test
    void frozenAccountRejectsOutgoingTransfer() {
        bank.freezeAccount("1001");

        assertThrows(AccountFrozenException.class,
                () -> bank.transfer("1001", "1002", BigDecimal.TEN, DATE));
    }

    @Test
    void rejectedTransferToFrozenTargetPreservesBothAccounts() {
        bank.freezeAccount("1002");
        BigDecimal sourceBalance = source.getBalance();
        BigDecimal targetBalance = target.getBalance();
        List<Transaction> sourceHistory = source.getTransactionHistory();
        List<Transaction> targetHistory = target.getTransactionHistory();

        assertThrows(AccountFrozenException.class,
                () -> bank.transfer("1001", "1002", BigDecimal.TEN, DATE));

        assertEquals(sourceBalance, source.getBalance());
        assertEquals(targetBalance, target.getBalance());
        assertEquals(sourceHistory, source.getTransactionHistory());
        assertEquals(targetHistory, target.getTransactionHistory());
    }
}

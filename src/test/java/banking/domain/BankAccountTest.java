package banking.domain;

import banking.domain.exception.InsufficientFundsException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 8);

    private final Bank bank = new Bank();
    private final Customer customer = new Customer("C001", "Hamza");

    @Test
    void depositIncreasesBalance() {
        BankAccount account = openAccount(AccountType.CHECKING);

        account.deposit(new BigDecimal("125.50"), DATE);

        assertEquals(new BigDecimal("125.50"), account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "10.001"})
    void depositRejectsInvalidAmount(String amount) {
        BankAccount account = openAccount(AccountType.CHECKING);

        assertThrows(InvalidTransactionException.class,
                () -> account.deposit(new BigDecimal(amount), DATE));
    }

    @Test
    void depositRequiresDate() {
        BankAccount account = openAccount(AccountType.CHECKING);

        assertThrows(InvalidTransactionException.class,
                () -> account.deposit(new BigDecimal("10"), null));
    }

    @Test
    void checkingAccountCanWithdrawEntireBalance() {
        BankAccount account = openAccount(AccountType.CHECKING);
        account.deposit(new BigDecimal("150"), DATE);

        account.withdraw(new BigDecimal("150"), DATE);

        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void savingsAccountCanWithdrawDownToMinimumBalance() {
        BankAccount account = openAccount(AccountType.SAVINGS);
        account.deposit(new BigDecimal("150"), DATE);

        account.withdraw(new BigDecimal("50"), DATE);

        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void checkingAccountRejectsWithdrawalAboveBalance() {
        BankAccount account = openAccount(AccountType.CHECKING);
        account.deposit(new BigDecimal("150"), DATE);

        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("150.01"), DATE));
    }

    @Test
    void savingsAccountRejectsWithdrawalBelowMinimumBalance() {
        BankAccount account = openAccount(AccountType.SAVINGS);
        account.deposit(new BigDecimal("150"), DATE);

        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("50.01"), DATE));
    }

    @Test
    void rejectedWithdrawalPreservesBalance() {
        BankAccount account = openAccount(AccountType.SAVINGS);
        account.deposit(new BigDecimal("150"), DATE);

        try {
            account.withdraw(new BigDecimal("50.01"), DATE);
        } catch (InsufficientFundsException expected) {
            // Bu test reddin bakiye üzerindeki etkisini kontrol eder.
        }

        assertEquals(new BigDecimal("150.00"), account.getBalance());
    }

    @Test
    void withdrawalRejectsInvalidAmount() {
        BankAccount account = openAccount(AccountType.CHECKING);

        assertThrows(InvalidTransactionException.class,
                () -> account.withdraw(BigDecimal.ZERO, DATE));
    }

    @Test
    void withdrawalRequiresDate() {
        BankAccount account = openAccount(AccountType.CHECKING);

        assertThrows(InvalidTransactionException.class,
                () -> account.withdraw(new BigDecimal("10"), null));
    }

    private BankAccount openAccount(AccountType type) {
        return bank.openAccount("1001", customer, type);
    }
}
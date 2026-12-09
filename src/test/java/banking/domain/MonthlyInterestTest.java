package banking.domain;

import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonthlyInterestTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);

    private final Bank bank = new Bank();
    private final Customer customer = new Customer("C001", "Hamza");

    @Test
    void checkingAccountAppliesHalfPercentMonthlyInterest() {
        BankAccount account = openFundedAccount(AccountType.CHECKING, "1000.00");

        account.applyMonthlyInterest(DATE);

        assertEquals(new BigDecimal("1005.00"), account.getBalance());
    }

    @Test
    void savingsAccountAppliesTwoPercentMonthlyInterest() {
        BankAccount account = openFundedAccount(AccountType.SAVINGS, "1000.00");

        account.applyMonthlyInterest(DATE);

        assertEquals(new BigDecimal("1020.00"), account.getBalance());
    }

    @Test
    void recordsRoundedInterestWithSuppliedDate() {
        BankAccount account = openFundedAccount(AccountType.CHECKING, "1.00");

        account.applyMonthlyInterest(DATE);

        assertEquals(
                new Transaction(Transaction.Type.INTEREST, new BigDecimal("0.01"), DATE),
                account.getTransactionHistory().get(1));
    }

    @Test
    void rejectsSecondInterestApplicationInSameMonth() {
        BankAccount account = openFundedAccount(AccountType.SAVINGS, "1000.00");
        account.applyMonthlyInterest(DATE);

        assertThrows(InvalidTransactionException.class,
                () -> account.applyMonthlyInterest(DATE.plusDays(1)));
    }

    @Test
    void rejectsInterestForAnEarlierMonth() {
        BankAccount account = openFundedAccount(AccountType.SAVINGS, "1000.00");
        account.applyMonthlyInterest(DATE);

        assertThrows(InvalidTransactionException.class,
                () -> account.applyMonthlyInterest(DATE.minusMonths(1)));
    }

    @Test
    void appliesInterestToUpdatedBalanceInFollowingMonth() {
        BankAccount account = openFundedAccount(AccountType.SAVINGS, "1000.00");
        account.applyMonthlyInterest(DATE);

        account.applyMonthlyInterest(DATE.plusMonths(1));

        assertEquals(new BigDecimal("1040.40"), account.getBalance());
    }

    @Test
    void rejectsInterestWithoutDate() {
        BankAccount account = openFundedAccount(AccountType.SAVINGS, "1000.00");

        assertThrows(InvalidTransactionException.class,
                () -> account.applyMonthlyInterest(null));
    }

    @Test
    void zeroInterestDoesNotCreateTransaction() {
        BankAccount account = bank.openAccount("1001", customer, AccountType.SAVINGS);

        account.applyMonthlyInterest(DATE);

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void zeroInterestStillCountsAsProcessingTheMonth() {
        BankAccount account = bank.openAccount("1001", customer, AccountType.SAVINGS);
        account.applyMonthlyInterest(DATE);
        account.deposit(new BigDecimal("1000.00"), DATE.plusDays(1));

        assertThrows(InvalidTransactionException.class,
                () -> account.applyMonthlyInterest(DATE.plusDays(1)));
    }

    private BankAccount openFundedAccount(AccountType type, String amount) {
        BankAccount account = bank.openAccount("1001", customer, type);
        account.deposit(new BigDecimal(amount), DATE.minusDays(1));
        return account;
    }
}

package banking.domain;

import banking.domain.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionHistoryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 8);

    private final Bank bank = new Bank();
    private final Customer customer = new Customer("C001", "Hamza");

    @Test
    void newAccountHasEmptyHistory() {
        BankAccount account = openCheckingAccount("1001");

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    void recordsDepositsAndWithdrawalsInOperationOrder() {
        BankAccount account = openCheckingAccount("1001");
        LocalDate withdrawalDate = DATE.plusDays(1);

        account.deposit(new BigDecimal("200"), DATE);
        account.withdraw(new BigDecimal("50"), withdrawalDate);

        assertEquals(List.of(
                new Transaction(Transaction.Type.DEPOSIT, new BigDecimal("200.00"), DATE),
                new Transaction(
                        Transaction.Type.WITHDRAWAL, new BigDecimal("50.00"), withdrawalDate)
        ), account.getTransactionHistory());
    }

    @Test
    void recordsTransferOnBothAccounts() {
        BankAccount source = openCheckingAccount("1001");
        BankAccount target = openCheckingAccount("1002");
        LocalDate transferDate = DATE.plusDays(1);
        BigDecimal amount = new BigDecimal("40.50");
        source.deposit(new BigDecimal("200"), DATE);

        bank.transfer("1001", "1002", amount, transferDate);

        assertEquals(
                new Transaction(Transaction.Type.TRANSFER_OUT, amount, transferDate),
                source.getTransactionHistory().get(1));
        assertEquals(
                List.of(new Transaction(Transaction.Type.TRANSFER_IN, amount, transferDate)),
                target.getTransactionHistory());
    }

    @Test
    void rejectedTransferPreservesHistoryOnBothAccounts() {
        BankAccount source = openCheckingAccount("1001");
        BankAccount target = openCheckingAccount("1002");
        source.deposit(new BigDecimal("20"), DATE);
        List<Transaction> sourceHistory = source.getTransactionHistory();
        List<Transaction> targetHistory = target.getTransactionHistory();

        assertThrows(InsufficientFundsException.class,
                () -> bank.transfer("1001", "1002", new BigDecimal("30"), DATE));

        assertEquals(sourceHistory, source.getTransactionHistory());
        assertEquals(targetHistory, target.getTransactionHistory());
    }

    @Test
    void returnedHistoryCannotBeModified() {
        BankAccount account = openCheckingAccount("1001");
        account.deposit(BigDecimal.TEN, DATE);
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(UnsupportedOperationException.class, () -> history.remove(0));
    }

    @Test
    void previouslyReturnedHistoryDoesNotIncludeLaterOperations() {
        BankAccount account = openCheckingAccount("1001");
        account.deposit(BigDecimal.TEN, DATE);
        List<Transaction> history = account.getTransactionHistory();

        account.deposit(BigDecimal.TEN, DATE.plusDays(1));

        assertEquals(1, history.size());
    }

    private BankAccount openCheckingAccount(String accountNumber) {
        return bank.openAccount(accountNumber, customer, AccountType.CHECKING);
    }
}

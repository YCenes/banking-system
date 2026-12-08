package banking.domain;

import banking.domain.exception.DuplicateAccountException;
import banking.domain.exception.InvalidAccountDataException;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankTest {

    private final Bank bank = new Bank();
    private final Customer customer = new Customer("C001", "Hamza");

    @Test
    void opensCheckingAccount() {
        BankAccount account = bank.openAccount("1001", customer, AccountType.CHECKING);

        assertInstanceOf(CheckingAccount.class, account);
    }

    @Test
    void opensSavingsAccount() {
        BankAccount account = bank.openAccount("1002", customer, AccountType.SAVINGS);

        assertInstanceOf(SavingsAccount.class, account);
    }

    @Test
    void opensAccountWithZeroBalance() {
        BankAccount account = bank.openAccount("1001", customer, AccountType.CHECKING);

        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    void assignsAccountToRequestedCustomer() {
        BankAccount account = bank.openAccount("1001", customer, AccountType.CHECKING);

        assertEquals(customer, account.getCustomer());
    }

    @Test
    void rejectsDuplicateAccountNumberAcrossAccountTypes() {
        bank.openAccount("1001", customer, AccountType.CHECKING);

        assertThrows(DuplicateAccountException.class,
                () -> bank.openAccount(" 1001 ", customer, AccountType.SAVINGS));
    }

    @Test
    void rejectsBlankAccountNumber() {
        assertThrows(InvalidAccountDataException.class,
                () -> bank.openAccount(" ", customer, AccountType.CHECKING));
    }

    @Test
    void rejectsMissingCustomer() {
        assertThrows(InvalidAccountDataException.class,
                () -> bank.openAccount("1001", null, AccountType.CHECKING));
    }

    @Test
    void rejectsMissingAccountType() {
        assertThrows(InvalidAccountDataException.class,
                () -> bank.openAccount("1001", customer, null));
    }
}

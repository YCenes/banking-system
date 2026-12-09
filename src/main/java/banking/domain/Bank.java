package banking.domain;

import banking.domain.exception.AccountNotFoundException;
import banking.domain.exception.DuplicateAccountException;
import banking.domain.exception.InvalidAccountDataException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Bank {

    private final Map<String, BankAccount> accounts = new HashMap<>();

    public BankAccount openAccount(String accountNumber, Customer customer, AccountType type) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountDataException("Hesap numarası boş olamaz.");
        }
        if (customer == null) {
            throw new InvalidAccountDataException("Hesap sahibi belirtilmelidir.");
        }
        if (type == null) {
            throw new InvalidAccountDataException("Hesap türü belirtilmelidir.");
        }

        String normalizedNumber = accountNumber.strip();
        if (accounts.containsKey(normalizedNumber)) {
            throw new DuplicateAccountException(normalizedNumber);
        }

        BankAccount account = switch (type) {
            case CHECKING -> new CheckingAccount(normalizedNumber, customer);
            case SAVINGS -> new SavingsAccount(normalizedNumber, customer);
        };

        accounts.put(normalizedNumber, account);
        return account;
    }

    public void transfer(String sourceNumber, String targetNumber,
                         BigDecimal amount, LocalDate date) {
        BankAccount source = requireAccount(sourceNumber);
        BankAccount target = requireAccount(targetNumber);

        if (source == target) {
            throw new InvalidTransactionException(
                    "Gönderen ve alıcı hesap aynı olamaz.");
        }

        source.transferTo(target, amount, date);
    }

    public BigDecimal deposit(String accountNumber, BigDecimal amount, LocalDate date) {
        BankAccount account = requireAccount(accountNumber);
        account.deposit(amount, date);
        return account.getBalance();
    }

    public BigDecimal withdraw(String accountNumber, BigDecimal amount, LocalDate date) {
        BankAccount account = requireAccount(accountNumber);
        account.withdraw(amount, date);
        return account.getBalance();
    }

    public BigDecimal applyMonthlyInterest(String accountNumber, LocalDate date) {
        BankAccount account = requireAccount(accountNumber);
        account.applyMonthlyInterest(date);
        return account.getBalance();
    }

    public BigDecimal getBalance(String accountNumber) {
        return requireAccount(accountNumber).getBalance();
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        return requireAccount(accountNumber).getTransactionHistory();
    }

    public void freezeAccount(String accountNumber) {
        requireAccount(accountNumber).freeze();
    }

    private BankAccount requireAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountDataException("Hesap numarası boş olamaz.");
        }

        String normalizedNumber = accountNumber.strip();
        BankAccount account = accounts.get(normalizedNumber);
        if (account == null) {
            throw new AccountNotFoundException(normalizedNumber);
        }

        return account;
    }
}

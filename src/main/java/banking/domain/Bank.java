package banking.domain;

import banking.domain.exception.DuplicateAccountException;
import banking.domain.exception.InvalidAccountDataException;

import java.util.HashMap;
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
}

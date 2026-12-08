package banking.domain;

import banking.domain.exception.InsufficientFundsException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class BankAccount {

    private final String accountNumber;
    private final Customer customer;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO;

    BankAccount(String accountNumber, Customer customer) {
        this.accountNumber = accountNumber;
        this.customer = customer;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public final void deposit(BigDecimal amount, LocalDate date) {
        BigDecimal validAmount = validateTransaction(amount, date);
        balance = balance.add(validAmount);
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, validAmount, date));
    }

    public final void withdraw(BigDecimal amount, LocalDate date) {
        BigDecimal validAmount = validateTransaction(amount, date);
        BigDecimal remainingBalance = balance.subtract(validAmount);
        BigDecimal minimumBalance = minimumBalanceAfterWithdrawal();

        if (remainingBalance.compareTo(minimumBalance) < 0) {
            throw new InsufficientFundsException(
                    "Çekim sonrası bakiye en az " + minimumBalance.toPlainString()
                            + " TL olmalıdır.");
        }

        balance = remainingBalance;
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, validAmount, date));
    }

    protected abstract BigDecimal minimumBalanceAfterWithdrawal();

    private BigDecimal validateTransaction(BigDecimal amount, LocalDate date) {
        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidTransactionException(
                    "İşlem tutarı pozitif ve kuruş hassasiyetinde olmalıdır.");
        }
        if (date == null) {
            throw new InvalidTransactionException("İşlem tarihi belirtilmelidir.");
        }
        return amount.setScale(2);
    }
}
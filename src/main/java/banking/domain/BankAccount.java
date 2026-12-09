package banking.domain;

import banking.domain.exception.AccountFrozenException;
import banking.domain.exception.InsufficientFundsException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public abstract class BankAccount {

    private final String accountNumber;
    private final Customer customer;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO;
    private YearMonth lastInterestMonth;
    private boolean frozen;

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

    public final List<Transaction> getTransactionHistory() {
        return List.copyOf(transactions);
    }

    public boolean isFrozen() {
        return frozen;
    }

    final void freeze() {
        requireActive();
        frozen = true;
    }

    private void requireActive() {
        if (frozen) {
            throw new AccountFrozenException(accountNumber);
        }
    }

    public final void deposit(BigDecimal amount, LocalDate date) {
        requireActive();
        BigDecimal validAmount = validateTransaction(amount, date);
        balance = balance.add(validAmount);
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, validAmount, date));
    }

    public final void withdraw(BigDecimal amount, LocalDate date) {
        requireActive();
        BigDecimal validAmount = validateTransaction(amount, date);
        balance = balanceAfterDebit(validAmount);
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, validAmount, date));
    }

    final void transferTo(BankAccount target, BigDecimal amount, LocalDate date) {
        requireActive();
        target.requireActive();
        BigDecimal validAmount = validateTransaction(amount, date);
        BigDecimal sourceBalance = balanceAfterDebit(validAmount);
        BigDecimal targetBalance = target.balance.add(validAmount);

        balance = sourceBalance;
        target.balance = targetBalance;
        transactions.add(new Transaction(Transaction.Type.TRANSFER_OUT, validAmount, date));
        target.transactions.add(
                new Transaction(Transaction.Type.TRANSFER_IN, validAmount, date));
    }

    private BigDecimal balanceAfterDebit(BigDecimal amount) {
        BigDecimal remainingBalance = balance.subtract(amount);
        BigDecimal minimumBalance = minimumBalanceAfterWithdrawal();

        if (remainingBalance.compareTo(minimumBalance) < 0) {
            throw new InsufficientFundsException(
                    "İşlem sonrası bakiye en az " + minimumBalance.toPlainString()
                            + " TL olmalıdır.");
        }

        return remainingBalance;
    }

    protected abstract BigDecimal minimumBalanceAfterWithdrawal();

    public final void applyMonthlyInterest(LocalDate date) {
        requireActive();
        if (date == null) {
            throw new InvalidTransactionException("Faiz uygulama tarihi belirtilmelidir.");
        }

        YearMonth month = YearMonth.from(date);
        if (lastInterestMonth != null && !month.isAfter(lastInterestMonth)) {
            throw new InvalidTransactionException(
                    "Faiz, son işlenen aydan sonraki bir ay için uygulanmalıdır.");
        }

        BigDecimal interest = balance.multiply(monthlyInterestRate())
                .setScale(2, RoundingMode.HALF_UP);

        if (interest.signum() > 0) {
            balance = balance.add(interest);
            transactions.add(new Transaction(Transaction.Type.INTEREST, interest, date));
        }

        lastInterestMonth = month;
    }

    protected abstract BigDecimal monthlyInterestRate();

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

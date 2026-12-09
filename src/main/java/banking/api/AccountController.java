package banking.api;

import banking.domain.AccountType;
import banking.domain.Bank;
import banking.domain.BankAccount;
import banking.domain.Customer;
import banking.domain.Transaction;
import banking.domain.exception.AccountFrozenException;
import banking.domain.exception.AccountNotFoundException;
import banking.domain.exception.DuplicateAccountException;
import banking.domain.exception.InsufficientFundsException;
import banking.domain.exception.InvalidAccountDataException;
import banking.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final Bank bank;

    public AccountController(Bank bank) {
        this.bank = bank;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse openAccount(@RequestBody OpenAccountRequest request) {
        Customer customer = new Customer(request.customerId(), request.customerName());

        // İki HTTP isteği aynı hesap numarasıyla eşzamanlı hesap açamasın.
        synchronized (bank) {
            BankAccount account = bank.openAccount(
                    request.accountNumber(), customer, request.type());

            return new AccountResponse(
                    account.getAccountNumber(),
                    account.getCustomer().id(),
                    request.type(),
                    account.getBalance());
        }
    }

    @PostMapping("/{accountNumber}/deposits")
    public BalanceResponse deposit(@PathVariable("accountNumber") String accountNumber,
                                   @RequestBody MoneyRequest request) {
        synchronized (bank) {
            return new BalanceResponse(
                    bank.deposit(accountNumber, request.amount(), request.date()));
        }
    }

    @PostMapping("/{accountNumber}/withdrawals")
    public BalanceResponse withdraw(@PathVariable("accountNumber") String accountNumber,
                                    @RequestBody MoneyRequest request) {
        synchronized (bank) {
            return new BalanceResponse(
                    bank.withdraw(accountNumber, request.amount(), request.date()));
        }
    }

    @PostMapping("/{sourceNumber}/transfers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transfer(@PathVariable("sourceNumber") String sourceNumber,
                         @RequestBody TransferRequest request) {
        synchronized (bank) {
            bank.transfer(sourceNumber, request.targetAccountNumber(),
                    request.amount(), request.date());
        }
    }

    @PostMapping("/{accountNumber}/monthly-interest")
    public BalanceResponse applyMonthlyInterest(
            @PathVariable("accountNumber") String accountNumber,
            @RequestBody MonthlyInterestRequest request) {
        synchronized (bank) {
            return new BalanceResponse(
                    bank.applyMonthlyInterest(accountNumber, request.date()));
        }
    }

    @GetMapping("/{accountNumber}/balance")
    public BalanceResponse getBalance(
            @PathVariable("accountNumber") String accountNumber) {
        synchronized (bank) {
            return new BalanceResponse(bank.getBalance(accountNumber));
        }
    }

    @GetMapping("/{accountNumber}/transactions")
    public List<Transaction> getTransactionHistory(
            @PathVariable("accountNumber") String accountNumber) {
        synchronized (bank) {
            return bank.getTransactionHistory(accountNumber);
        }
    }

    @PostMapping("/{accountNumber}/freeze")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void freezeAccount(
            @PathVariable("accountNumber") String accountNumber) {
        synchronized (bank) {
            bank.freezeAccount(accountNumber);
        }
    }

    @ExceptionHandler(AccountFrozenException.class)
    ProblemDetail accountFrozen(AccountFrozenException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ProblemDetail accountNotFound(AccountNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(InvalidTransactionException.class)
    ProblemDetail invalidTransaction(InvalidTransactionException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    ProblemDetail insufficientFunds(InsufficientFundsException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InvalidAccountDataException.class)
    ProblemDetail invalidAccountData(InvalidAccountDataException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(DuplicateAccountException.class)
    ProblemDetail duplicateAccount(DuplicateAccountException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    public record MonthlyInterestRequest(LocalDate date) {
    }

    public record TransferRequest(
            String targetAccountNumber,
            BigDecimal amount,
            LocalDate date) {
    }

    public record MoneyRequest(BigDecimal amount, LocalDate date) {
    }

    public record BalanceResponse(BigDecimal balance) {
    }

    public record OpenAccountRequest(
            String accountNumber,
            String customerId,
            String customerName,
            AccountType type) {
    }

    public record AccountResponse(
            String accountNumber,
            String customerId,
            AccountType type,
            BigDecimal balance) {
    }
}

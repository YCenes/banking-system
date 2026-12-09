package banking.api;

import banking.domain.AccountType;
import banking.domain.Bank;
import banking.domain.BankAccount;
import banking.domain.Customer;
import banking.domain.exception.DuplicateAccountException;
import banking.domain.exception.InvalidAccountDataException;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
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

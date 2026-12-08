package banking.domain.exception;

public final class AccountNotFoundException extends BankingException {

    public AccountNotFoundException(String accountNumber) {
        super("Hesap bulunamadı: " + accountNumber);
    }
}

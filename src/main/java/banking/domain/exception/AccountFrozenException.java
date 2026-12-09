package banking.domain.exception;

public final class AccountFrozenException extends BankingException {

    public AccountFrozenException(String accountNumber) {
        super("Hesap dondurulmuş: " + accountNumber);
    }
}

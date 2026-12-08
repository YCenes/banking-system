package banking.domain.exception;

public final class InvalidTransactionException extends BankingException {

    public InvalidTransactionException(String message) {
        super(message);
    }
}
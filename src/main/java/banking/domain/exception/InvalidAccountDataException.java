package banking.domain.exception;

public final class InvalidAccountDataException extends BankingException {

    public InvalidAccountDataException(String message) {
        super(message);
    }
}

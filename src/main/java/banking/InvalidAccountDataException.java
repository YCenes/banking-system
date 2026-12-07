package banking;

public final class InvalidAccountDataException extends BankingException {

    public InvalidAccountDataException(String message) {
        super(message);
    }
}
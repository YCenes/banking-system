package banking.domain.exception;

public final class DuplicateAccountException extends BankingException {

    public DuplicateAccountException(String accountNumber) {
        super("Bu hesap numarası zaten kullanılıyor: " + accountNumber);
    }
}

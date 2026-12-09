package banking.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(Type type, BigDecimal amount, LocalDate date) {

    public enum Type {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_OUT,
        TRANSFER_IN,
        INTEREST
    }
}

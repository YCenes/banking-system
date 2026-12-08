package banking.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

record Transaction(Type type, BigDecimal amount, LocalDate date) {

    enum Type {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_OUT,
        TRANSFER_IN
    }
}

package banking.domain;

import banking.domain.exception.InvalidAccountDataException;

public record Customer(String id, String name) {

    public Customer {
        if (id == null || id.isBlank()) {
            throw new InvalidAccountDataException("Müşteri kimliği boş olamaz.");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidAccountDataException("Müşteri adı boş olamaz.");
        }
    }
}

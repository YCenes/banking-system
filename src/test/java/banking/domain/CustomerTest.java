package banking.domain;

import banking.domain.exception.InvalidAccountDataException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @Test
    void rejectsBlankCustomerId() {
        assertThrows(InvalidAccountDataException.class,
                () -> new Customer(" ", "Hamza"));
    }

    @Test
    void rejectsBlankCustomerName() {
        assertThrows(InvalidAccountDataException.class,
                () -> new Customer("C001", " "));
    }
}

package restaurant.model;

import org.junit.jupiter.api.Test;
import restaurant.exception.InvalidCustomerException;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void shouldCreateValidCustomer() {
        assertDoesNotThrow(
                () -> new Customer(
                        "C001", "Elif Naz", "elif@example.com"
                )
        );
    }

    @Test
    void shouldRejectEmptyCustomerId() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer(
                        "", "Elif", "elif@example.com"
                )
        );
    }

    @Test
    void shouldRejectEmptyCustomerName() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer(
                        "C001", "", "elif@example.com"
                )
        );
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer(
                        "C001", "Elif", "invalid-email"
                )
        );
    }

    @Test
    void shouldRejectNullEmail() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer("C001", "Elif", null)
        );
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer(
                        "C001", null, "elif@example.com"
                )
        );
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(
                InvalidCustomerException.class,
                () -> new Customer(
                        null, "Elif", "elif@example.com"
                )
        );
    }
}

package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    private final LocalDate date =
            LocalDate.of(2026, 12, 7);

    @Test
    void shouldCreateValidPayment() {

        Payment payment = new Payment(
                new BigDecimal("250.00"),
                PaymentMethod.CASH,
                date
        );

        assertEquals(
                new BigDecimal("250.00"),
                payment.getAmount()
        );
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(PaymentFailedException.class,
                () -> new Payment(
                        new BigDecimal("-100"),
                        PaymentMethod.CASH,
                        date
                ));
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(PaymentFailedException.class,
                () -> new Payment(
                        BigDecimal.ZERO,
                        PaymentMethod.CASH,
                        date
                ));
    }

    @Test
    void shouldRejectNullAmount() {

        assertThrows(PaymentFailedException.class,
                () -> new Payment(
                        null,
                        PaymentMethod.CASH,
                        date
                ));
    }

    @Test
    void shouldRejectNullMethod() {

        assertThrows(PaymentFailedException.class,
                () -> new Payment(
                        new BigDecimal("100"),
                        null,
                        date
                ));
    }

    @Test
    void shouldRejectNullDate() {

        assertThrows(PaymentFailedException.class,
                () -> new Payment(
                        new BigDecimal("100"),
                        PaymentMethod.CASH,
                        null
                ));
    }
}

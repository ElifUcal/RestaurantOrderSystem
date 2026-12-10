package restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;
import restaurant.model.Payment;

import static org.junit.jupiter.api.Assertions.*;

class CreditCardPaymentTest {

    private final LocalDate date =
            LocalDate.of(2026, 12, 7);

    @Test
    void shouldAcceptAuthorizedPayment() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"), true
                );

        Payment payment = strategy.pay(
                new BigDecimal("250"), date
        );

        assertEquals(
                PaymentMethod.CREDIT_CARD,
                payment.getMethod()
        );
    }

    @Test
    void shouldRejectDeclinedCard() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"), false
                );

        assertThrows(PaymentFailedException.class,
                () -> strategy.pay(
                        new BigDecimal("250"), date
                ));
    }

    @Test
    void shouldRejectInsufficientLimit() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("100"), true
                );

        assertThrows(PaymentFailedException.class,
                () -> strategy.pay(
                        new BigDecimal("250"), date
                ));
    }

    @Test
    void shouldRejectNegativeLimit() {

        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(
                        new BigDecimal("-100"), true
                ));
    }

    @Test
    void shouldRejectNullLimit() {

        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(null, true));
    }

    @Test
    void shouldRejectInvalidPaymentAmount() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"), true
                );

        assertThrows(PaymentFailedException.class,
                () -> strategy.pay(BigDecimal.ZERO, date));
    }

        @Test
    void shouldAcceptExactCreditCardLimit() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("250"),
                        true
                );

        assertDoesNotThrow(
                () -> strategy.pay(
                        new BigDecimal("250"),
                        date
                )
        );
    }

    @Test
    void shouldRejectPaymentWithZeroLimit() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        BigDecimal.ZERO,
                        true
                );

        assertThrows(
                PaymentFailedException.class,
                () -> strategy.pay(
                        new BigDecimal("250"),
                        date
                )
        );
    }

    @Test
    void shouldRejectNullPaymentAmount() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"),
                        true
                );

        assertThrows(
                PaymentFailedException.class,
                () -> strategy.pay(null, date)
        );
    }

    @Test
    void shouldRejectNullPaymentDate() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"),
                        true
                );

        assertThrows(
                PaymentFailedException.class,
                () -> strategy.pay(
                        new BigDecimal("250"),
                        null
                )
        );
    }

    @Test
    void shouldReturnCorrectPaymentAmount() {

        PaymentStrategy strategy =
                new CreditCardPayment(
                        new BigDecimal("1000"),
                        true
                );

        Payment payment = strategy.pay(
                new BigDecimal("250.00"),
                date
        );

        assertEquals(
                new BigDecimal("250.00"),
                payment.getAmount()
        );
    }
}

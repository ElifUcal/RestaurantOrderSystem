package restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;
import restaurant.model.Payment;

import static org.junit.jupiter.api.Assertions.*;

class CashPaymentTest {

    private final LocalDate date =
            LocalDate.of(2026, 12, 7);

    @Test
    void shouldAcceptSufficientCash() {

        PaymentStrategy strategy = new CashPayment(
                new BigDecimal("500")
        );

        Payment payment = strategy.pay(
                new BigDecimal("250"),
                date
        );

        assertEquals(
                PaymentMethod.CASH,
                payment.getMethod()
        );
    }

    @Test
    void shouldAcceptExactCash() {

        PaymentStrategy strategy = new CashPayment(
                new BigDecimal("250")
        );

        assertDoesNotThrow(
                () -> strategy.pay(
                        new BigDecimal("250"), date
                )
        );
    }

    @Test
    void shouldRejectInsufficientCash() {

        PaymentStrategy strategy = new CashPayment(
                new BigDecimal("100")
        );

        assertThrows(PaymentFailedException.class,
                () -> strategy.pay(
                        new BigDecimal("250"), date
                ));
    }

    @Test
    void shouldRejectNegativeReceivedAmount() {

        assertThrows(PaymentFailedException.class,
                () -> new CashPayment(
                        new BigDecimal("-100")
                ));
    }

    @Test
    void shouldRejectNullReceivedAmount() {

        assertThrows(PaymentFailedException.class,
                () -> new CashPayment(null));
    }

    @Test
    void shouldRejectInvalidPaymentAmount() {

        PaymentStrategy strategy =
                new CashPayment(new BigDecimal("500"));

        assertThrows(PaymentFailedException.class,
                () -> strategy.pay(BigDecimal.ZERO, date));
    }

        @Test
    void shouldRejectZeroReceivedAmount() {

        assertThrows(
                PaymentFailedException.class,
                () -> new CashPayment(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectNullPaymentAmount() {

        PaymentStrategy strategy =
                new CashPayment(new BigDecimal("500"));

        assertThrows(
                PaymentFailedException.class,
                () -> strategy.pay(null, date)
        );
    }

    @Test
    void shouldRejectNullPaymentDate() {

        PaymentStrategy strategy =
                new CashPayment(new BigDecimal("500"));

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
                new CashPayment(new BigDecimal("500"));

        Payment payment = strategy.pay(
                new BigDecimal("250.00"),
                date
        );

        assertEquals(
                new BigDecimal("250.00"),
                payment.getAmount()
        );
    }

    @Test
    void shouldReturnCorrectPaymentDate() {

        PaymentStrategy strategy =
                new CashPayment(new BigDecimal("500"));

        Payment payment = strategy.pay(
                new BigDecimal("250"),
                date
        );

        assertEquals(date, payment.getPaymentDate());
    }
}

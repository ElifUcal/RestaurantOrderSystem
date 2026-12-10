package restaurant.observer;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import restaurant.enums.OrderStatus;
import restaurant.exception.RestaurantException;

import static org.junit.jupiter.api.Assertions.*;

class OrderEventTest {

    @Test
    void shouldCreateValidOrderEvent() {

        assertDoesNotThrow(
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        OrderStatus.PAID,
                        new BigDecimal("500.00")
                )
        );
    }

    @Test
    void shouldRejectNullOrderId() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        null,
                        OrderStatus.PENDING,
                        OrderStatus.PAID,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectBlankOrderId() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "",
                        OrderStatus.PENDING,
                        OrderStatus.PAID,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectNullPreviousStatus() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "ORD001",
                        null,
                        OrderStatus.PAID,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectNullNewStatus() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        null,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectUnchangedStatus() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        OrderStatus.PENDING,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectNullTotal() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        OrderStatus.PAID,
                        null
                )
        );
    }

    @Test
    void shouldRejectNegativeTotal() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        OrderStatus.PAID,
                        new BigDecimal("-100")
                )
        );
    }

    @Test
    void shouldAllowZeroTotalForCancelledOrder() {

        assertDoesNotThrow(
                () -> new OrderEvent(
                        "ORD001",
                        OrderStatus.PENDING,
                        OrderStatus.CANCELLED,
                        BigDecimal.ZERO
                )
        );
    }
}
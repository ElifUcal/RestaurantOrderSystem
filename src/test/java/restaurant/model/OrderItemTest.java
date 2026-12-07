package restaurant.model;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import restaurant.exception.InvalidMenuItemException;
import restaurant.exception.InvalidQuantityException;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    private final MenuItem hamburger = new Food(
            "F001", "Hamburger", new BigDecimal("250.00")
    );

    @Test
    void shouldCreateValidOrderItem() {
        assertDoesNotThrow(
                () -> new OrderItem(hamburger, 2)
        );
    }

    @Test
    void shouldCalculateCorrectSubtotal() {
        OrderItem item = new OrderItem(hamburger, 2);

        assertEquals(
                new BigDecimal("500.00"),
                item.getSubtotal()
        );
    }

    @Test
    void shouldRejectZeroQuantity() {
        assertThrows(
                InvalidQuantityException.class,
                () -> new OrderItem(hamburger, 0)
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {
        assertThrows(
                InvalidQuantityException.class,
                () -> new OrderItem(hamburger, -2)
        );
    }

    @Test
    void shouldRejectNullMenuItem() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new OrderItem(null, 2)
        );
    }

    @Test
    void shouldCalculateSubtotalWithDecimalPrice() {
        MenuItem drink = new Drink(
                "D001", "Cola", new BigDecimal("35.50")
        );

        OrderItem item = new OrderItem(drink, 3);

        assertEquals(
                new BigDecimal("106.50"),
                item.getSubtotal()
        );
    }
}

package restaurant.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantExceptionTest {

    @Test
    void shouldPreserveExceptionMessage() {

        RestaurantException exception = assertThrows(
                RestaurantException.class,
                () -> {
                    throw new RestaurantException("Restaurant error");
                }
        );

        assertEquals("Restaurant error", exception.getMessage());
    }

    @Test
    void shouldInheritFromRestaurantException() {

        assertThrows(
                RestaurantException.class,
                () -> {
                    throw new InvalidQuantityException("Invalid quantity");
                }
        );
    }
}

package restaurant.observer;

import java.math.BigDecimal;

import restaurant.enums.OrderStatus;
import restaurant.exception.RestaurantException;

public record OrderEvent(
        String orderId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        BigDecimal total
) {

    public OrderEvent {

        if (orderId == null || orderId.isBlank()) {
            throw new RestaurantException(
                    "Event order ID cannot be empty."
            );
        }

        if (previousStatus == null || newStatus == null) {
            throw new RestaurantException(
                    "Order status cannot be null."
            );
        }

        if (previousStatus == newStatus) {
            throw new RestaurantException(
                    "Order status must change."
            );
        }

        if (total == null || total.signum() < 0) {
            throw new RestaurantException(
                    "Invalid order total."
            );
        }
    }
}
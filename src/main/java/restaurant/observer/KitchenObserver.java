package restaurant.observer;

import java.util.ArrayList;
import java.util.List;

import restaurant.enums.OrderStatus;
import restaurant.exception.RestaurantException;

public class KitchenObserver implements OrderObserver {

    private final List<OrderEvent> notifications =
            new ArrayList<>();

    @Override
    public void update(OrderEvent event) {

        if (event == null) {
            throw new RestaurantException(
                    "Order event cannot be null."
            );
        }

        if (event.newStatus() == OrderStatus.PAID
                || event.newStatus() == OrderStatus.CANCELLED) {

            notifications.add(event);
        }
    }

    public List<OrderEvent> getNotifications() {

        return List.copyOf(notifications);
    }
}
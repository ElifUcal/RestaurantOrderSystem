package restaurant.observer;

import java.util.ArrayList;
import java.util.List;

import restaurant.exception.RestaurantException;

public class CustomerObserver implements OrderObserver {

    private final List<OrderEvent> notifications =
            new ArrayList<>();

    @Override
    public void update(OrderEvent event) {

        if (event == null) {
            throw new RestaurantException(
                    "Order event cannot be null."
            );
        }

        notifications.add(event);
    }

    public List<OrderEvent> getNotifications() {

        return List.copyOf(notifications);
    }
}
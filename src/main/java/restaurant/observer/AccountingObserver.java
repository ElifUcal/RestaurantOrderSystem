package restaurant.observer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import restaurant.enums.OrderStatus;
import restaurant.exception.RestaurantException;

public class AccountingObserver implements OrderObserver {

    private final List<OrderEvent> paymentRecords =
            new ArrayList<>();

    @Override
    public void update(OrderEvent event) {

        if (event == null) {
            throw new RestaurantException(
                    "Order event cannot be null."
            );
        }

        if (event.newStatus() == OrderStatus.PAID) {

            paymentRecords.add(event);
        }
    }

    public List<OrderEvent> getPaymentRecords() {

        return List.copyOf(paymentRecords);
    }

    public BigDecimal getTotalRevenue() {

        return paymentRecords.stream()
                .map(OrderEvent::total)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}
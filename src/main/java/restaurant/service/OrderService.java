package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import restaurant.exception.*;
import restaurant.model.*;
import restaurant.payment.PaymentStrategy;
import restaurant.observer.OrderObserver;

public class OrderService {

    private final MenuService menuService;

    private final Map<String, Order> orders =
            new LinkedHashMap<>();

    public OrderService(MenuService menuService) {

        if (menuService == null) {
            throw new RestaurantException(
                    "Menu service cannot be null."
            );
        }

        this.menuService = menuService;
    }

    public Order createOrder(
            String id,
            Customer customer,
            LocalDate orderDate
    ) {

        Order order = new Order(
                id,
                customer,
                orderDate
        );

        if (orders.containsKey(id)) {
            throw new RestaurantException(
                    "Order ID already exists."
            );
        }

        orders.put(id, order);

        return order;
    }

    public Order getOrder(String id) {

        if (id == null || id.isBlank()
                || !orders.containsKey(id)) {

            throw new OrderNotFoundException(
                    "Order not found: " + id
            );
        }

        return orders.get(id);
    }

    public List<Order> getOrders() {

        return List.copyOf(orders.values());
    }

    public void addItemToOrder(
            String orderId,
            String menuItemId,
            int quantity
    ) {

        Order order = getOrder(orderId);

        MenuItem item =
                menuService.getMenuItem(menuItemId);

        order.addItem(item, quantity);
    }

    public void removeItemFromOrder(
            String orderId,
            String menuItemId,
            int quantity
    ) {

        getOrder(orderId)
                .removeItem(menuItemId, quantity);
    }

    public BigDecimal getOrderTotal(String orderId) {

        return getOrder(orderId).getTotal();
    }

    public Payment payOrder(
            String orderId,
            PaymentStrategy strategy,
            LocalDate paymentDate
    ) {

        return getOrder(orderId)
                .pay(strategy, paymentDate);
    }

    public void cancelOrder(String orderId) {

        getOrder(orderId).cancel();
    }

    public void addObserverToOrder(
            String orderId,
            OrderObserver observer
    ) {

        getOrder(orderId).addObserver(observer);
    }

    public void removeObserverFromOrder(
            String orderId,
            OrderObserver observer
    ) {

        getOrder(orderId).removeObserver(observer);
    }

    public List<String> getOrderNotificationErrors(
            String orderId
    ) {

        return getOrder(orderId)
                .getNotificationErrors();
    }
}
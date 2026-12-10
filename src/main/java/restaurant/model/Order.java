package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import restaurant.enums.OrderStatus;
import restaurant.exception.*;
import restaurant.payment.PaymentStrategy;
import restaurant.observer.OrderObserver;
import restaurant.observer.OrderEvent;

public class Order {

    private final String id;
    private final Customer customer;
    private final LocalDate orderDate;
    private final List<OrderItem> items;

    private final List<OrderObserver> observers;
    private final List<String> notificationErrors;

    private OrderStatus status;
    private Optional<Payment> payment;

    public Order(
            String id,
            Customer customer,
            LocalDate orderDate
    ) {

        if (id == null || id.isBlank()) {
            throw new RestaurantException(
                    "Order ID cannot be empty."
            );
        }

        if (customer == null) {
            throw new InvalidCustomerException(
                    "Order must have a customer."
            );
        }

        if (orderDate == null) {
            throw new RestaurantException(
                    "Order date cannot be null."
            );
        }

        this.id = id;
        this.customer = customer;
        this.orderDate = orderDate;

        this.items = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.notificationErrors = new ArrayList<>();

        this.status = OrderStatus.PENDING;
        this.payment = Optional.empty();
    }

    public void addObserver(OrderObserver observer) {

        if (observer == null) {
            throw new RestaurantException(
                    "Observer cannot be null."
            );
        }

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {

        if (observer == null) {
            throw new RestaurantException(
                    "Observer cannot be null."
            );
        }

        observers.remove(observer);
    }

    private void notifyObservers(OrderEvent event) {

        for (OrderObserver observer : List.copyOf(observers)) {

            try {

                observer.update(event);

            } catch (RuntimeException exception) {

                notificationErrors.add(
                        "Notification failed for order "
                        + event.orderId()
                        + ": "
                        + exception
                );
            }
        }
    }

    private void changeStatus(OrderStatus newStatus) {

        OrderEvent event = new OrderEvent(
                id,
                this.status,
                newStatus,
                getTotal()
        );

        this.status = newStatus;

        notifyObservers(event);
    }

    public void addItem(MenuItem menuItem, int quantity) {

        ensurePending();

        OrderItem newItem = new OrderItem(
                menuItem,
                quantity
        );

        for (int i = 0; i < items.size(); i++) {

            OrderItem existingItem = items.get(i);

            if (existingItem.getMenuItem().getId()
                    .equals(menuItem.getId())) {

                MenuItem existingMenuItem =
                        existingItem.getMenuItem();

                if (!existingMenuItem.getName()
                        .equals(menuItem.getName())
                        || existingMenuItem.getType()
                        != menuItem.getType()
                        || existingMenuItem.getPrice()
                        .compareTo(menuItem.getPrice()) != 0) {

                    throw new InvalidMenuItemException(
                            "Conflicting menu item ID."
                    );
                }

                long combinedQuantity =
                        (long) existingItem.getQuantity()
                        + quantity;

                if (combinedQuantity > Integer.MAX_VALUE) {

                    throw new InvalidQuantityException(
                            "Quantity is too large."
                    );
                }

                items.set(i, new OrderItem(
                        existingMenuItem,
                        (int) combinedQuantity
                ));

                return;
            }
        }

        items.add(newItem);
    }

    public void removeItem(String menuItemId, int quantity) {

        ensurePending();

        if (quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be positive."
            );
        }

        for (int i = 0; i < items.size(); i++) {

            OrderItem item = items.get(i);

            if (item.getMenuItem().getId()
                    .equals(menuItemId)) {

                if (quantity > item.getQuantity()) {

                    throw new InvalidQuantityException(
                            "Cannot remove more than ordered."
                    );
                }

                if (quantity == item.getQuantity()) {

                    items.remove(i);

                } else {

                    items.set(i, new OrderItem(
                            item.getMenuItem(),
                            item.getQuantity() - quantity
                    ));
                }

                return;
            }
        }

        throw new MenuItemNotFoundException(
                "Item not found in order."
        );
    }

    public BigDecimal getTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    public Payment pay(
            PaymentStrategy strategy,
            LocalDate paymentDate
    ) {

        ensurePending();

        if (items.isEmpty()) {

            throw new EmptyOrderException(
                    "Cannot pay an empty order."
            );
        }

        if (strategy == null) {

            throw new PaymentFailedException(
                    "Payment strategy cannot be null."
            );
        }

        if (paymentDate == null ||
                paymentDate.isBefore(orderDate)) {

            throw new PaymentFailedException(
                    "Invalid payment date."
            );
        }

        Payment result = strategy.pay(
                getTotal(),
                paymentDate
        );

        if (result == null ||
                result.getAmount().compareTo(getTotal()) != 0 ||
                !result.getPaymentDate().equals(paymentDate)) {

            throw new PaymentFailedException(
                    "Invalid payment result."
            );
        }

        this.payment = Optional.of(result);

        changeStatus(OrderStatus.PAID);

        return result;
    }

    public void cancel() {

        ensurePending();

        changeStatus(OrderStatus.CANCELLED);
    }

    private void ensurePending() {

        if (status != OrderStatus.PENDING) {

            throw new InvalidOrderStateException(
                    "Only pending orders can be modified."
            );
        }
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Optional<Payment> getPayment() {
        return payment;
    }

    public List<String> getNotificationErrors() {

        return List.copyOf(notificationErrors);
    }
}
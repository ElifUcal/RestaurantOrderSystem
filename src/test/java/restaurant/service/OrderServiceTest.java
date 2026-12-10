package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.enums.OrderStatus;
import restaurant.enums.PaymentMethod;
import restaurant.exception.*;
import restaurant.model.*;
import restaurant.payment.*;
import restaurant.observer.*;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private MenuService menuService;
    private OrderService orderService;
    private Customer customer;
    private LocalDate date;

    @BeforeEach
    void setUp() {

        date = LocalDate.of(2026, 12, 7);

        menuService = new MenuService();

        menuService.addMenuItem(new Food(
                "F001",
                "Hamburger",
                new BigDecimal("250.00")
        ));

        menuService.addMenuItem(new Drink(
                "D001",
                "Cola",
                new BigDecimal("60.00")
        ));

        orderService = new OrderService(menuService);

        customer = new Customer(
                "C001",
                "Elif Naz",
                "elif@example.com"
        );

        orderService.createOrder(
                "ORD001",
                customer,
                date
        );
    }

    @Test
    void shouldRejectNullMenuService() {

        assertThrows(
                RestaurantException.class,
                () -> new OrderService(null)
        );
    }

    @Test
    void shouldCreateOrder() {

        Order order = orderService.createOrder(
                "ORD002", customer, date
        );

        assertEquals("ORD002", order.getId());
    }

    @Test
    void shouldRejectDuplicateOrderId() {

        assertThrows(
                RestaurantException.class,
                () -> orderService.createOrder(
                        "ORD001", customer, date
                )
        );
    }

    @Test
    void shouldRejectInvalidCustomer() {

        assertThrows(
                InvalidCustomerException.class,
                () -> orderService.createOrder(
                        "ORD002", null, date
                )
        );
    }

    @Test
    void shouldRejectInvalidOrderDate() {

        assertThrows(
                RestaurantException.class,
                () -> orderService.createOrder(
                        "ORD002", customer, null
                )
        );
    }

    @Test
    void shouldRejectInvalidOrderId() {

        assertThrows(
                RestaurantException.class,
                () -> orderService.createOrder(
                        "", customer, date
                )
        );
    }

    @Test
    void shouldFindOrderById() {

        assertEquals(
                "ORD001",
                orderService.getOrder("ORD001").getId()
        );
    }

    @Test
    void shouldRejectUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrder("UNKNOWN")
        );
    }

    @Test
    void shouldRejectNullOrderId() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrder(null)
        );
    }

    @Test
    void shouldRejectBlankOrderId() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrder("")
        );
    }

    @Test
    void shouldReturnAllOrders() {

        orderService.createOrder(
                "ORD002", customer, date
        );

        assertEquals(
                2,
                orderService.getOrders().size()
        );
    }

    @Test
    void shouldReturnEmptyOrderList() {

        OrderService emptyService =
                new OrderService(menuService);

        assertTrue(emptyService.getOrders().isEmpty());
    }

    @Test
    void shouldProtectOrderCollection() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> orderService.getOrders().clear()
        );
    }

    @Test
    void shouldAddItemToOrder() {

        orderService.addItemToOrder(
                "ORD001", "F001", 2
        );

        assertEquals(
                2,
                orderService.getOrder("ORD001")
                        .getItems().get(0).getQuantity()
        );
    }

    @Test
    void shouldRejectUnknownMenuItem() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> orderService.addItemToOrder(
                        "ORD001", "UNKNOWN", 1
                )
        );
    }

    @Test
    void shouldRejectAddingToUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.addItemToOrder(
                        "UNKNOWN", "F001", 1
                )
        );
    }

    @Test
    void shouldRejectInvalidQuantity() {

        assertThrows(
                InvalidQuantityException.class,
                () -> orderService.addItemToOrder(
                        "ORD001", "F001", 0
                )
        );
    }

    @Test
    void shouldRemoveItemFromOrder() {

        orderService.addItemToOrder(
                "ORD001", "F001", 2
        );

        orderService.removeItemFromOrder(
                "ORD001", "F001", 1
        );

        assertEquals(
                1,
                orderService.getOrder("ORD001")
                        .getItems().get(0).getQuantity()
        );
    }

    @Test
    void shouldRejectRemovingMissingItem() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> orderService.removeItemFromOrder(
                        "ORD001", "F001", 1
                )
        );
    }

    @Test
    void shouldRejectRemovingFromUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.removeItemFromOrder(
                        "UNKNOWN", "F001", 1
                )
        );
    }

    @Test
    void shouldCalculateOrderTotal() {

        orderService.addItemToOrder(
                "ORD001", "F001", 2
        );

        orderService.addItemToOrder(
                "ORD001", "D001", 2
        );

        assertEquals(
                new BigDecimal("620.00"),
                orderService.getOrderTotal("ORD001")
        );
    }

    @Test
    void shouldRejectTotalForUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderTotal("UNKNOWN")
        );
    }

    @Test
    void shouldPayOrderWithCash() {

        orderService.addItemToOrder(
                "ORD001", "F001", 1
        );

        Payment payment = orderService.payOrder(
                "ORD001",
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertEquals(
                PaymentMethod.CASH,
                payment.getMethod()
        );
    }

    @Test
    void shouldPayOrderWithCreditCard() {

        orderService.addItemToOrder(
                "ORD001", "F001", 1
        );

        Payment payment = orderService.payOrder(
                "ORD001",
                new CreditCardPayment(
                        new BigDecimal("500"), true
                ),
                date
        );

        assertEquals(
                PaymentMethod.CREDIT_CARD,
                payment.getMethod()
        );
    }

    @Test
    void shouldRejectInsufficientCash() {

        orderService.addItemToOrder(
                "ORD001", "F001", 1
        );

        assertThrows(
                PaymentFailedException.class,
                () -> orderService.payOrder(
                        "ORD001",
                        new CashPayment(
                                new BigDecimal("100")
                        ),
                        date
                )
        );
    }

    @Test
    void shouldRejectPayingEmptyOrder() {

        assertThrows(
                EmptyOrderException.class,
                () -> orderService.payOrder(
                        "ORD001",
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        date
                )
        );
    }

    @Test
    void shouldRejectPayingUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.payOrder(
                        "UNKNOWN",
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        date
                )
        );
    }

    @Test
    void shouldCancelOrder() {

        orderService.cancelOrder("ORD001");

        assertEquals(
                OrderStatus.CANCELLED,
                orderService.getOrder("ORD001").getStatus()
        );
    }

    @Test
    void shouldRejectCancellingUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.cancelOrder("UNKNOWN")
        );
    }

    @Test
    void shouldRejectAddingToCancelledOrder() {

        orderService.cancelOrder("ORD001");

        assertThrows(
                InvalidOrderStateException.class,
                () -> orderService.addItemToOrder(
                        "ORD001", "F001", 1
                )
        );
    }

    @Test
    void shouldRejectCancellingPaidOrder() {

        orderService.addItemToOrder(
                "ORD001", "F001", 1
        );

        orderService.payOrder(
                "ORD001",
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertThrows(
                InvalidOrderStateException.class,
                () -> orderService.cancelOrder("ORD001")
        );
    }

        @Test
    void shouldAddObserverToOrder() {

        KitchenObserver kitchen =
                new KitchenObserver();

        orderService.addObserverToOrder(
                "ORD001", kitchen
        );

        orderService.addItemToOrder(
                "ORD001", "F001", 1
        );

        orderService.payOrder(
                "ORD001",
                new CashPayment(
                        new BigDecimal("500")
                ),
                date
        );

        assertEquals(
                1,
                kitchen.getNotifications().size()
        );
    }

    @Test
    void shouldRemoveObserverFromOrder() {

        KitchenObserver kitchen =
                new KitchenObserver();

        orderService.addObserverToOrder(
                "ORD001", kitchen
        );

        orderService.removeObserverFromOrder(
                "ORD001", kitchen
        );

        orderService.cancelOrder("ORD001");

        assertTrue(
                kitchen.getNotifications().isEmpty()
        );
    }

    @Test
    void shouldRejectObserverForUnknownOrder() {

        KitchenObserver kitchen =
                new KitchenObserver();

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.addObserverToOrder(
                        "UNKNOWN", kitchen
                )
        );
    }

    @Test
    void shouldRejectNullObserver() {

        assertThrows(
                RestaurantException.class,
                () -> orderService.addObserverToOrder(
                        "ORD001", null
                )
        );
    }

    @Test
    void shouldRejectRemovingObserverFromUnknownOrder() {

        KitchenObserver kitchen =
                new KitchenObserver();

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.removeObserverFromOrder(
                        "UNKNOWN", kitchen
                )
        );
    }

    @Test
    void shouldRejectRemovingNullObserver() {

        assertThrows(
                RestaurantException.class,
                () -> orderService.removeObserverFromOrder(
                        "ORD001", null
                )
        );
    }

    @Test
    void shouldNotifyObserversThroughOrderService() {

        KitchenObserver kitchen =
                new KitchenObserver();

        CustomerObserver customerObserver =
                new CustomerObserver();

        AccountingObserver accounting =
                new AccountingObserver();

        orderService.addObserverToOrder(
                "ORD001", kitchen
        );

        orderService.addObserverToOrder(
                "ORD001", customerObserver
        );

        orderService.addObserverToOrder(
                "ORD001", accounting
        );

        orderService.addItemToOrder(
                "ORD001", "F001", 2
        );

        orderService.payOrder(
                "ORD001",
                new CashPayment(
                        new BigDecimal("1000")
                ),
                date
        );

        assertAll(
                () -> assertEquals(
                        1,
                        kitchen.getNotifications().size()
                ),
                () -> assertEquals(
                        1,
                        customerObserver.getNotifications().size()
                ),
                () -> assertEquals(
                        new BigDecimal("500.00"),
                        accounting.getTotalRevenue()
                )
        );
    }

    @Test
    void shouldReturnEmptyNotificationErrors() {

        assertTrue(
                orderService.getOrderNotificationErrors(
                        "ORD001"
                ).isEmpty()
        );
    }

    @Test
    void shouldReturnObserverNotificationErrors() {

        OrderObserver failingObserver = event -> {
            throw new RestaurantException(
                    "Notification failed."
            );
        };

        orderService.addObserverToOrder(
                "ORD001", failingObserver
        );

        orderService.cancelOrder("ORD001");

        assertEquals(
                1,
                orderService.getOrderNotificationErrors(
                        "ORD001"
                ).size()
        );
    }

    @Test
    void shouldRejectNotificationErrorsForUnknownOrder() {

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderNotificationErrors(
                        "UNKNOWN"
                )
        );
    }

    @Test
    void shouldNotNotifyObserverOfDifferentOrder() {

        KitchenObserver kitchen =
                new KitchenObserver();

        orderService.createOrder(
                "ORD002", customer, date
        );

        orderService.addObserverToOrder(
                "ORD001", kitchen
        );

        orderService.cancelOrder("ORD002");

        assertTrue(
                kitchen.getNotifications().isEmpty()
        );
    }
}

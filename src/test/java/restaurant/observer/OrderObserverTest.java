package restaurant.observer;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.enums.OrderStatus;
import restaurant.exception.*;
import restaurant.model.*;
import restaurant.payment.CashPayment;

import static org.junit.jupiter.api.Assertions.*;

class OrderObserverTest {

    private Order order;
    private KitchenObserver kitchen;
    private CustomerObserver customerObserver;
    private AccountingObserver accounting;
    private LocalDate date;

    @BeforeEach
    void setUp() {

        date = LocalDate.of(2026, 12, 7);

        Customer customer = new Customer(
                "C001",
                "Elif Naz",
                "elif@example.com"
        );

        order = new Order(
                "ORD001",
                customer,
                date
        );

        order.addItem(
                new Food(
                        "F001",
                        "Hamburger",
                        new BigDecimal("250.00")
                ),
                2
        );

        kitchen = new KitchenObserver();
        customerObserver = new CustomerObserver();
        accounting = new AccountingObserver();
    }

    private void payOrder() {

        order.pay(
                new CashPayment(new BigDecimal("1000")),
                date
        );
    }

    @Test
    void shouldNotifyKitchenAfterPayment() {

        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                1,
                kitchen.getNotifications().size()
        );
    }

    @Test
    void shouldNotifyCustomerAfterPayment() {

        order.addObserver(customerObserver);

        payOrder();

        assertEquals(
                OrderStatus.PAID,
                customerObserver.getNotifications()
                        .get(0).newStatus()
        );
    }

    @Test
    void shouldNotifyAllRegisteredObservers() {

        order.addObserver(kitchen);
        order.addObserver(customerObserver);
        order.addObserver(accounting);

        payOrder();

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
                        1,
                        accounting.getPaymentRecords().size()
                )
        );
    }

    @Test
    void shouldRecordRevenueAfterPayment() {

        order.addObserver(accounting);

        payOrder();

        assertEquals(
                new BigDecimal("500.00"),
                accounting.getTotalRevenue()
        );
    }

    @Test
    void shouldNotifyKitchenAfterCancellation() {

        order.addObserver(kitchen);

        order.cancel();

        assertEquals(
                OrderStatus.CANCELLED,
                kitchen.getNotifications()
                        .get(0).newStatus()
        );
    }

    @Test
    void shouldNotifyCustomerAfterCancellation() {

        order.addObserver(customerObserver);

        order.cancel();

        assertEquals(
                OrderStatus.CANCELLED,
                customerObserver.getNotifications()
                        .get(0).newStatus()
        );
    }

    @Test
    void shouldNotRecordCancelledOrderAsRevenue() {

        order.addObserver(accounting);

        order.cancel();

        assertEquals(
                BigDecimal.ZERO,
                accounting.getTotalRevenue()
        );
    }

    @Test
    void shouldNotNotifyRemovedObserver() {

        order.addObserver(kitchen);

        order.removeObserver(kitchen);

        payOrder();

        assertTrue(
                kitchen.getNotifications().isEmpty()
        );
    }

    @Test
    void shouldPreventDuplicateObserverRegistration() {

        order.addObserver(kitchen);
        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                1,
                kitchen.getNotifications().size()
        );
    }

    @Test
    void shouldRejectNullObserverRegistration() {

        assertThrows(
                RestaurantException.class,
                () -> order.addObserver(null)
        );
    }

    @Test
    void shouldRejectRemovingNullObserver() {

        assertThrows(
                RestaurantException.class,
                () -> order.removeObserver(null)
        );
    }

    @Test
    void shouldAllowRemovingUnregisteredObserver() {

        assertDoesNotThrow(
                () -> order.removeObserver(kitchen)
        );
    }

    @Test
    void shouldNotNotifyAfterFailedPayment() {

        order.addObserver(customerObserver);

        assertThrows(
                PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("100")
                        ),
                        date
                )
        );

        assertTrue(
                customerObserver.getNotifications().isEmpty()
        );
    }

    @Test
    void shouldIncludeCorrectOrderIdInEvent() {

        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                "ORD001",
                kitchen.getNotifications().get(0).orderId()
        );
    }

    @Test
    void shouldIncludePreviousStatusInEvent() {

        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                OrderStatus.PENDING,
                kitchen.getNotifications()
                        .get(0).previousStatus()
        );
    }

    @Test
    void shouldIncludeCorrectTotalInEvent() {

        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                new BigDecimal("500.00"),
                kitchen.getNotifications().get(0).total()
        );
    }

    @Test
    void shouldProtectKitchenNotificationList() {

        order.addObserver(kitchen);

        payOrder();

        assertThrows(
                UnsupportedOperationException.class,
                () -> kitchen.getNotifications().clear()
        );
    }

    @Test
    void shouldProtectCustomerNotificationList() {

        order.addObserver(customerObserver);

        payOrder();

        assertThrows(
                UnsupportedOperationException.class,
                () -> customerObserver
                        .getNotifications().clear()
        );
    }

    @Test
    void shouldProtectAccountingRecordList() {

        order.addObserver(accounting);

        payOrder();

        assertThrows(
                UnsupportedOperationException.class,
                () -> accounting
                        .getPaymentRecords().clear()
        );
    }

    @Test
    void shouldRejectNullKitchenEvent() {

        assertThrows(
                RestaurantException.class,
                () -> kitchen.update(null)
        );
    }

    @Test
    void shouldRejectNullCustomerEvent() {

        assertThrows(
                RestaurantException.class,
                () -> customerObserver.update(null)
        );
    }

    @Test
    void shouldRejectNullAccountingEvent() {

        assertThrows(
                RestaurantException.class,
                () -> accounting.update(null)
        );
    }

    @Test
    void shouldContinueNotifyingAfterObserverFailure() {

        OrderObserver failingObserver = event -> {

            throw new RestaurantException(
                    "Notification failed."
            );
        };

        order.addObserver(failingObserver);
        order.addObserver(kitchen);

        payOrder();

        assertEquals(
                1,
                kitchen.getNotifications().size()
        );
    }

    @Test
    void shouldPreservePaidStatusAfterObserverFailure() {

        OrderObserver failingObserver = event -> {

            throw new RestaurantException(
                    "Notification failed."
            );
        };

        order.addObserver(failingObserver);

        payOrder();

        assertEquals(
                OrderStatus.PAID,
                order.getStatus()
        );
    }

    @Test
    void shouldRecordObserverNotificationFailure() {

        OrderObserver failingObserver = event -> {

            throw new RestaurantException(
                    "Notification failed."
            );
        };

        order.addObserver(failingObserver);

        payOrder();

        assertEquals(
                1,
                order.getNotificationErrors().size()
        );
    }

    @Test
    void shouldCalculateRevenueFromMultipleOrders() {

        accounting.update(new OrderEvent(
                "ORD001",
                OrderStatus.PENDING,
                OrderStatus.PAID,
                new BigDecimal("500.00")
        ));

        accounting.update(new OrderEvent(
                "ORD002",
                OrderStatus.PENDING,
                OrderStatus.PAID,
                new BigDecimal("300.00")
        ));

        assertEquals(
                new BigDecimal("800.00"),
                accounting.getTotalRevenue()
        );
    }

    @Test
    void shouldReturnZeroWhenNoPaymentsExist() {

        assertEquals(
                BigDecimal.ZERO,
                accounting.getTotalRevenue()
        );
    }

    @Test
    void shouldProtectNotificationErrors() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> order.getNotificationErrors().clear()
        );
    }

    @Test
    void shouldNotNotifyObserversTwiceForSamePayment() {

        order.addObserver(kitchen);

        payOrder();

        assertThrows(
                InvalidOrderStateException.class,
                this::payOrder
        );

        assertEquals(
                1,
                kitchen.getNotifications().size()
        );
    }
}
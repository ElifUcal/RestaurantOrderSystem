package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.enums.OrderStatus;
import restaurant.exception.*;
import restaurant.payment.*;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Order order;
    private Customer customer;
    private MenuItem hamburger;
    private MenuItem cola;
    private LocalDate date;

    @BeforeEach
    void setUp() {

        date = LocalDate.of(2026, 12, 7);

        customer = new Customer(
                "C001",
                "Elif Naz",
                "elif@example.com"
        );

        order = new Order(
                "ORD001",
                customer,
                date
        );

        hamburger = new Food(
                "F001",
                "Hamburger",
                new BigDecimal("250.00")
        );

        cola = new Drink(
                "D001",
                "Cola",
                new BigDecimal("60.00")
        );
    }

    @Test
    void shouldCreatePendingOrder() {
        assertEquals(
                OrderStatus.PENDING,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectEmptyOrderId() {

        assertThrows(RestaurantException.class,
                () -> new Order("", customer, date));
    }

    @Test
    void shouldRejectNullCustomer() {

        assertThrows(InvalidCustomerException.class,
                () -> new Order("ORD002", null, date));
    }

    @Test
    void shouldRejectNullOrderDate() {

        assertThrows(RestaurantException.class,
                () -> new Order("ORD002", customer, null));
    }

    @Test
    void shouldAddItem() {

        order.addItem(hamburger, 2);

        assertEquals(1, order.getItems().size());
    }

    @Test
    void shouldMergeSameMenuItem() {

        order.addItem(hamburger, 2);
        order.addItem(hamburger, 3);

        assertEquals(
                5,
                order.getItems().get(0).getQuantity()
        );
    }

    @Test
    void shouldRejectInvalidQuantity() {

        assertThrows(InvalidQuantityException.class,
                () -> order.addItem(hamburger, 0));
    }

    @Test
    void shouldRejectNullItem() {

        assertThrows(InvalidMenuItemException.class,
                () -> order.addItem(null, 1));
    }

    @Test
    void shouldRejectConflictingMenuItemId() {

        order.addItem(hamburger, 1);

        MenuItem other = new Food(
                "F001",
                "Hamburger",
                new BigDecimal("300")
        );

        assertThrows(InvalidMenuItemException.class,
                () -> order.addItem(other, 1));
    }

    @Test
    void shouldRejectQuantityOverflow() {

        order.addItem(hamburger, Integer.MAX_VALUE);

        assertThrows(InvalidQuantityException.class,
                () -> order.addItem(hamburger, 1));
    }

    @Test
    void shouldRemovePartialQuantity() {

        order.addItem(hamburger, 3);

        order.removeItem("F001", 1);

        assertEquals(
                2,
                order.getItems().get(0).getQuantity()
        );
    }

    @Test
    void shouldRemoveEntireItem() {

        order.addItem(hamburger, 2);

        order.removeItem("F001", 2);

        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void shouldRejectRemovingMissingItem() {

        assertThrows(MenuItemNotFoundException.class,
                () -> order.removeItem("F999", 1));
    }

    @Test
    void shouldRejectRemovingExcessiveQuantity() {

        order.addItem(hamburger, 2);

        assertThrows(InvalidQuantityException.class,
                () -> order.removeItem("F001", 5));
    }

    @Test
    void shouldRejectRemovingZeroQuantity() {

        order.addItem(hamburger, 2);

        assertThrows(InvalidQuantityException.class,
                () -> order.removeItem("F001", 0));
    }

    @Test
    void shouldCalculateCorrectTotal() {

        order.addItem(hamburger, 2);
        order.addItem(cola, 2);

        assertEquals(
                new BigDecimal("620.00"),
                order.getTotal()
        );
    }

    @Test
    void shouldReturnZeroForEmptyOrder() {

        assertEquals(
                BigDecimal.ZERO,
                order.getTotal()
        );
    }

    @Test
    void shouldPayWithCash() {

        order.addItem(hamburger, 1);

        order.pay(
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertEquals(
                OrderStatus.PAID,
                order.getStatus()
        );
    }

    @Test
    void shouldPayWithCreditCard() {

        order.addItem(hamburger, 1);

        order.pay(
                new CreditCardPayment(
                        new BigDecimal("1000"), true
                ),
                date
        );

        assertEquals(
                OrderStatus.PAID,
                order.getStatus()
        );
    }

    @Test
    void shouldStoreSuccessfulPayment() {

        order.addItem(hamburger, 1);

        Payment payment = order.pay(
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertSame(
                payment,
                order.getPayment().orElseThrow()
        );
    }

    @Test
    void shouldHaveNoInitialPayment() {
        assertTrue(order.getPayment().isEmpty());
    }

    @Test
    void shouldRejectEmptyOrderPayment() {

        assertThrows(EmptyOrderException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        date
                ));
    }

    @Test
    void shouldRejectNullPaymentStrategy() {

        order.addItem(hamburger, 1);

        assertThrows(PaymentFailedException.class,
                () -> order.pay(null, date));
    }

    @Test
    void shouldRejectPaymentBeforeOrderDate() {

        order.addItem(hamburger, 1);

        assertThrows(PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        date.minusDays(1)
                ));
    }

    @Test
    void shouldRejectNullPaymentDate() {

        order.addItem(hamburger, 1);

        assertThrows(PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        null
                ));
    }

    @Test
    void shouldRejectInvalidStrategyResult() {

        order.addItem(hamburger, 1);

        PaymentStrategy invalidStrategy =
                (amount, paymentDate) -> null;

        assertThrows(PaymentFailedException.class,
                () -> order.pay(invalidStrategy, date));
    }

    @Test
    void shouldRejectIncorrectPaymentAmount() {

        order.addItem(hamburger, 1);

        PaymentStrategy invalidStrategy =
                (amount, paymentDate) -> new Payment(
                        BigDecimal.ONE,
                        restaurant.enums.PaymentMethod.CASH,
                        paymentDate
                );

        assertThrows(PaymentFailedException.class,
                () -> order.pay(invalidStrategy, date));
    }

    @Test
    void shouldRejectIncorrectPaymentDate() {

        order.addItem(hamburger, 1);

        PaymentStrategy invalidStrategy =
                (amount, paymentDate) -> new Payment(
                        amount,
                        restaurant.enums.PaymentMethod.CASH,
                        paymentDate.plusDays(1)
                );

        assertThrows(PaymentFailedException.class,
                () -> order.pay(invalidStrategy, date));
    }

    @Test
    void shouldRemainPendingAfterFailedPayment() {

        order.addItem(hamburger, 2);

        assertThrows(PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("100")
                        ),
                        date
                ));

        assertEquals(
                OrderStatus.PENDING,
                order.getStatus()
        );
    }

    @Test
    void shouldCancelPendingOrder() {

        order.cancel();

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectCancellingPaidOrder() {

        order.addItem(hamburger, 1);

        order.pay(
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertThrows(
                InvalidOrderStateException.class,
                order::cancel
        );
    }

    @Test
    void shouldRejectAddingToCancelledOrder() {

        order.cancel();

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.addItem(hamburger, 1)
        );
    }

    @Test
    void shouldRejectAddingToPaidOrder() {

        order.addItem(hamburger, 1);

        order.pay(
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.addItem(cola, 1)
        );
    }

    @Test
    void shouldRejectRemovingFromPaidOrder() {

        order.addItem(hamburger, 1);

        order.pay(
                new CashPayment(new BigDecimal("500")),
                date
        );

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.removeItem("F001", 1)
        );
    }

    @Test
    void shouldRejectDuplicatePayment() {

        order.addItem(hamburger, 1);

        PaymentStrategy strategy =
                new CashPayment(new BigDecimal("500"));

        order.pay(strategy, date);

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.pay(strategy, date)
        );
    }

    @Test
    void shouldRejectPayingCancelledOrder() {

        order.addItem(hamburger, 1);
        order.cancel();

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("500")
                        ),
                        date
                )
        );
    }

    @Test
    void shouldRejectCancellingAlreadyCancelledOrder() {

        order.cancel();

        assertThrows(
                InvalidOrderStateException.class,
                order::cancel
        );
    }

    @Test
    void shouldProtectInternalItemList() {

        order.addItem(hamburger, 1);

        assertThrows(
                UnsupportedOperationException.class,
                () -> order.getItems().clear()
        );
    }

        @Test
    void shouldRejectRemovingFromCancelledOrder() {

        order.addItem(hamburger, 2);

        order.cancel();

        assertThrows(
                InvalidOrderStateException.class,
                () -> order.removeItem("F001", 1)
        );
    }

    @Test
    void shouldHaveNoPaymentAfterFailedPayment() {

        order.addItem(hamburger, 2);

        assertThrows(
                PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("100")
                        ),
                        date
                )
        );

        assertTrue(order.getPayment().isEmpty());
    }

    @Test
    void shouldPreserveTotalAfterFailedPayment() {

        order.addItem(hamburger, 2);

        assertThrows(
                PaymentFailedException.class,
                () -> order.pay(
                        new CashPayment(
                                new BigDecimal("100")
                        ),
                        date
                )
        );

        assertEquals(
                new BigDecimal("500.00"),
                order.getTotal()
        );
    }

    @Test
    void shouldRejectNullOrderId() {

        assertThrows(
                RestaurantException.class,
                () -> new Order(null, customer, date)
        );
    }

    @Test
    void shouldHaveNoPaymentAfterCancellation() {

        order.cancel();

        assertTrue(order.getPayment().isEmpty());
    }

    @Test
    void shouldUpdateTotalAfterRemovingItem() {

        order.addItem(hamburger, 3);

        order.removeItem("F001", 1);

        assertEquals(
                new BigDecimal("500.00"),
                order.getTotal()
        );
    }

    @Test
    void shouldPreserveItemsAfterFailedRemoval() {

        order.addItem(hamburger, 2);

        assertThrows(
                InvalidQuantityException.class,
                () -> order.removeItem("F001", 5)
        );

        assertEquals(
                2,
                order.getItems().get(0).getQuantity()
        );
    }
}

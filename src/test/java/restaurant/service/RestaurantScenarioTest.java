package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import restaurant.enums.*;
import restaurant.factory.MenuItemFactory;
import restaurant.model.*;
import restaurant.payment.CreditCardPayment;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantScenarioTest {

    @Test
    void shouldCompleteFullRestaurantOrderScenario() {

        LocalDate date = LocalDate.of(2026, 12, 7);

        MenuItemFactory factory =
                new MenuItemFactory();

        MenuService menu = new MenuService();

        menu.addMenuItem(factory.createItem(
                MenuItemType.FOOD,
                "F001",
                "Hamburger",
                new BigDecimal("250.00")
        ));

        menu.addMenuItem(factory.createItem(
                MenuItemType.DRINK,
                "D001",
                "Cola",
                new BigDecimal("60.00")
        ));

        menu.addMenuItem(factory.createItem(
                MenuItemType.DESSERT,
                "S001",
                "Cheesecake",
                new BigDecimal("150.00")
        ));

        Customer customer = new Customer(
                "C001",
                "Elif Naz Ucal",
                "elif@example.com"
        );

        OrderService service =
                new OrderService(menu);

        service.createOrder(
                "ORD-DEMO", customer, date
        );

        service.addItemToOrder(
                "ORD-DEMO", "F001", 2
        );

        service.addItemToOrder(
                "ORD-DEMO", "D001", 2
        );

        service.addItemToOrder(
                "ORD-DEMO", "S001", 1
        );

        service.removeItemFromOrder(
                "ORD-DEMO", "D001", 1
        );

        Payment payment = service.payOrder(
                "ORD-DEMO",
                new CreditCardPayment(
                        new BigDecimal("1000.00"), true
                ),
                date
        );

        assertAll(
                () -> assertEquals(
                        new BigDecimal("710.00"),
                        payment.getAmount()
                ),
                () -> assertEquals(
                        PaymentMethod.CREDIT_CARD,
                        payment.getMethod()
                ),
                () -> assertEquals(
                        OrderStatus.PAID,
                        service.getOrder("ORD-DEMO")
                                .getStatus()
                )
        );
    }
}

package restaurant.factory;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import restaurant.enums.MenuItemType;
import restaurant.exception.InvalidMenuItemException;
import restaurant.model.*;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemFactoryTest {

    private final MenuItemFactory factory =
            new MenuItemFactory();

    @Test
    void shouldCreateFood() {

        MenuItem item = factory.createItem(
                MenuItemType.FOOD,
                "F001",
                "Hamburger",
                new BigDecimal("250")
        );

        assertInstanceOf(Food.class, item);
    }

    @Test
    void shouldCreateDrink() {

        MenuItem item = factory.createItem(
                MenuItemType.DRINK,
                "D001",
                "Cola",
                new BigDecimal("60")
        );

        assertInstanceOf(Drink.class, item);
    }

    @Test
    void shouldCreateDessert() {

        MenuItem item = factory.createItem(
                MenuItemType.DESSERT,
                "S001",
                "Cheesecake",
                new BigDecimal("150")
        );

        assertInstanceOf(Dessert.class, item);
    }

    @Test
    void shouldRejectNullType() {

        assertThrows(InvalidMenuItemException.class,
                () -> factory.createItem(
                        null,
                        "F001",
                        "Hamburger",
                        new BigDecimal("250")
                ));
    }

    @Test
    void shouldRejectInvalidPrice() {

        assertThrows(InvalidMenuItemException.class,
                () -> factory.createItem(
                        MenuItemType.FOOD,
                        "F001",
                        "Hamburger",
                        new BigDecimal("-100")
                ));
    }

    @Test
    void shouldRejectInvalidName() {

        assertThrows(InvalidMenuItemException.class,
                () -> factory.createItem(
                        MenuItemType.DRINK,
                        "D001",
                        "",
                        new BigDecimal("60")
                ));
    }
}

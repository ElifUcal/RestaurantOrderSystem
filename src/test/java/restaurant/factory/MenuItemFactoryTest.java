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

        @Test
    void shouldRejectInvalidItemId() {

        assertThrows(
                InvalidMenuItemException.class,
                () -> factory.createItem(
                        MenuItemType.FOOD,
                        "",
                        "Hamburger",
                        new BigDecimal("250")
                )
        );
    }

    @Test
    void shouldPreserveCreatedItemId() {

        MenuItem item = factory.createItem(
                MenuItemType.FOOD,
                "F001",
                "Hamburger",
                new BigDecimal("250.00")
        );

        assertEquals("F001", item.getId());
    }

    @Test
    void shouldPreserveCreatedItemName() {

        MenuItem item = factory.createItem(
                MenuItemType.DRINK,
                "D001",
                "Cola",
                new BigDecimal("60.00")
        );

        assertEquals("Cola", item.getName());
    }

    @Test
    void shouldPreserveCreatedItemPrice() {

        MenuItem item = factory.createItem(
                MenuItemType.DESSERT,
                "S001",
                "Cheesecake",
                new BigDecimal("150.00")
        );

        assertEquals(
                new BigDecimal("150.00"),
                item.getPrice()
        );
    }
}

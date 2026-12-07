package restaurant.model;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import restaurant.enums.MenuItemType;
import restaurant.exception.InvalidMenuItemException;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemTest {

    @Test
    void shouldCreateFoodItem() {
        MenuItem item = new Food(
                "F001", "Hamburger", new BigDecimal("250.00")
        );

        assertEquals(MenuItemType.FOOD, item.getType());
    }

    @Test
    void shouldCreateDrinkItem() {
        MenuItem item = new Drink(
                "D001", "Cola", new BigDecimal("60.00")
        );

        assertEquals(MenuItemType.DRINK, item.getType());
    }

    @Test
    void shouldCreateDessertItem() {
        MenuItem item = new Dessert(
                "S001", "Cheesecake", new BigDecimal("150.00")
        );

        assertEquals(MenuItemType.DESSERT, item.getType());
    }

    @Test
    void shouldRejectNegativePrice() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Food(
                        "F001", "Hamburger", new BigDecimal("-250")
                )
        );
    }

    @Test
    void shouldRejectZeroPrice() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Food("F001", "Hamburger", BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectNullPrice() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Food("F001", "Hamburger", null)
        );
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Drink("D001", "", new BigDecimal("60"))
        );
    }

    @Test
    void shouldRejectEmptyId() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Dessert("", "Cake", new BigDecimal("150"))
        );
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Food("F001", null, new BigDecimal("250"))
        );
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(
                InvalidMenuItemException.class,
                () -> new Food(null, "Burger", new BigDecimal("250"))
        );
    }
}

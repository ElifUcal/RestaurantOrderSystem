package restaurant.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.enums.MenuItemType;
import restaurant.exception.*;
import restaurant.model.*;

import static org.junit.jupiter.api.Assertions.*;

class MenuServiceTest {

    private MenuService service;
    private MenuItem hamburger;
    private MenuItem cola;
    private MenuItem cake;

    @BeforeEach
    void setUp() {

        service = new MenuService();

        hamburger = new Food(
                "F001", "Hamburger",
                new BigDecimal("250")
        );

        cola = new Drink(
                "D001", "Cola",
                new BigDecimal("60")
        );

        cake = new Dessert(
                "S001", "Cheesecake",
                new BigDecimal("150")
        );
    }

    @Test
    void shouldAddMenuItem() {

        service.addMenuItem(hamburger);

        assertEquals(1, service.getMenu().size());
    }

    @Test
    void shouldRejectNullItem() {

        assertThrows(
                InvalidMenuItemException.class,
                () -> service.addMenuItem(null)
        );
    }

    @Test
    void shouldRejectDuplicateItemId() {

        service.addMenuItem(hamburger);

        assertThrows(
                InvalidMenuItemException.class,
                () -> service.addMenuItem(hamburger)
        );
    }

    @Test
    void shouldFindMenuItemById() {

        service.addMenuItem(hamburger);

        assertSame(
                hamburger,
                service.getMenuItem("F001")
        );
    }

    @Test
    void shouldRejectUnknownMenuItem() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> service.getMenuItem("UNKNOWN")
        );
    }

    @Test
    void shouldRejectNullItemId() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> service.getMenuItem(null)
        );
    }

    @Test
    void shouldRejectBlankItemId() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> service.getMenuItem("")
        );
    }

    @Test
    void shouldReturnAllMenuItems() {

        service.addMenuItem(hamburger);
        service.addMenuItem(cola);
        service.addMenuItem(cake);

        assertEquals(3, service.getMenu().size());
    }

    @Test
    void shouldReturnEmptyMenu() {

        assertTrue(service.getMenu().isEmpty());
    }

    @Test
    void shouldPreserveInsertionOrder() {

        service.addMenuItem(cola);
        service.addMenuItem(hamburger);

        assertSame(
                cola,
                service.getMenu().get(0)
        );
    }

    @Test
    void shouldFilterFoodItems() {

        service.addMenuItem(hamburger);
        service.addMenuItem(cola);
        service.addMenuItem(cake);

        assertEquals(
                java.util.List.of(hamburger),
                service.getMenuByType(MenuItemType.FOOD)
        );
    }

    @Test
    void shouldFilterDrinkItems() {

        service.addMenuItem(hamburger);
        service.addMenuItem(cola);

        assertEquals(
                java.util.List.of(cola),
                service.getMenuByType(MenuItemType.DRINK)
        );
    }

    @Test
    void shouldReturnEmptyCategory() {

        service.addMenuItem(hamburger);

        assertTrue(
                service.getMenuByType(
                        MenuItemType.DESSERT
                ).isEmpty()
        );
    }

    @Test
    void shouldRejectNullCategory() {

        assertThrows(
                InvalidMenuItemException.class,
                () -> service.getMenuByType(null)
        );
    }

    @Test
    void shouldRemoveMenuItem() {

        service.addMenuItem(hamburger);
        service.removeMenuItem("F001");

        assertTrue(service.getMenu().isEmpty());
    }

    @Test
    void shouldRejectRemovingUnknownItem() {

        assertThrows(
                MenuItemNotFoundException.class,
                () -> service.removeMenuItem("UNKNOWN")
        );
    }

    @Test
    void shouldProtectMenuCollection() {

        service.addMenuItem(hamburger);

        assertThrows(
                UnsupportedOperationException.class,
                () -> service.getMenu().clear()
        );
    }
}

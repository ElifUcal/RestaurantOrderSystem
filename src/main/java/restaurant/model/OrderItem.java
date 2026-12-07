package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.InvalidMenuItemException;
import restaurant.exception.InvalidQuantityException;

public class OrderItem {

    private final MenuItem menuItem;
    private final int quantity;

    public OrderItem(MenuItem menuItem, int quantity) {

        if (menuItem == null) {
            throw new InvalidMenuItemException(
                    "Menu item cannot be null."
            );
        }

        if (quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than zero."
            );
        }

        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {

        return menuItem.getPrice().multiply(
                BigDecimal.valueOf(quantity)
        );
    }
}

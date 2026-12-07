package restaurant.model;

import java.math.BigDecimal;
import restaurant.enums.MenuItemType;
import restaurant.exception.InvalidMenuItemException;

public abstract class MenuItem {

    private final String id;
    private final String name;
    private final BigDecimal price;

    protected MenuItem(String id, String name, BigDecimal price) {

        if (id == null || id.isBlank()) {
            throw new InvalidMenuItemException(
                    "Menu item ID cannot be empty."
            );
        }

        if (name == null || name.isBlank()) {
            throw new InvalidMenuItemException(
                    "Menu item name cannot be empty."
            );
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidMenuItemException(
                    "Menu item price must be positive."
            );
        }

        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public abstract MenuItemType getType();
}

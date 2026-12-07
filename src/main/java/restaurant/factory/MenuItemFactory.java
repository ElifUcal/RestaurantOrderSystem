package restaurant.factory;

import java.math.BigDecimal;

import restaurant.enums.MenuItemType;
import restaurant.exception.InvalidMenuItemException;
import restaurant.model.*;

public class MenuItemFactory {

    public MenuItem createItem(
            MenuItemType type,
            String id,
            String name,
            BigDecimal price
    ) {

        if (type == null) {
            throw new InvalidMenuItemException(
                    "Menu item type cannot be null."
            );
        }

        return switch (type) {

            case FOOD -> new Food(id, name, price);

            case DRINK -> new Drink(id, name, price);

            case DESSERT -> new Dessert(id, name, price);
        };
    }
}

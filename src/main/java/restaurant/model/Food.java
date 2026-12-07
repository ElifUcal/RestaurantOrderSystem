package restaurant.model;

import java.math.BigDecimal;
import restaurant.enums.MenuItemType;

public class Food extends MenuItem {

    public Food(String id, String name, BigDecimal price) {
        super(id, name, price);
    }

    @Override
    public MenuItemType getType() {
        return MenuItemType.FOOD;
    }
}

package restaurant.model;

import java.math.BigDecimal;
import restaurant.enums.MenuItemType;

public class Dessert extends MenuItem {

    public Dessert(String id, String name, BigDecimal price) {
        super(id, name, price);
    }

    @Override
    public MenuItemType getType() {
        return MenuItemType.DESSERT;
    }
}

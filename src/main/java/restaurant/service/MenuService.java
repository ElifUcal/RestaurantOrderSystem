package restaurant.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import restaurant.enums.MenuItemType;
import restaurant.exception.InvalidMenuItemException;
import restaurant.exception.MenuItemNotFoundException;
import restaurant.model.MenuItem;

public class MenuService {

    private final Map<String, MenuItem> menuItems =
            new LinkedHashMap<>();

    public void addMenuItem(MenuItem item) {

        if (item == null) {
            throw new InvalidMenuItemException(
                    "Menu item cannot be null."
            );
        }

        if (menuItems.containsKey(item.getId())) {
            throw new InvalidMenuItemException(
                    "Menu item ID already exists."
            );
        }

        menuItems.put(item.getId(), item);
    }

    public MenuItem getMenuItem(String id) {

        if (id == null || id.isBlank()
                || !menuItems.containsKey(id)) {

            throw new MenuItemNotFoundException(
                    "Menu item not found: " + id
            );
        }

        return menuItems.get(id);
    }

    public List<MenuItem> getMenu() {

        return List.copyOf(menuItems.values());
    }

    public List<MenuItem> getMenuByType(MenuItemType type) {

        if (type == null) {
            throw new InvalidMenuItemException(
                    "Menu item type cannot be null."
            );
        }

        return menuItems.values()
                .stream()
                .filter(item -> item.getType() == type)
                .toList();
    }

    public void removeMenuItem(String id) {

        getMenuItem(id);

        menuItems.remove(id);
    }
}

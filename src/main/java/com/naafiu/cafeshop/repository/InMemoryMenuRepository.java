package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.BakeryItem;
import com.naafiu.cafeshop.model.CoffeeBeverage;
import com.naafiu.cafeshop.model.ColdDrink;
import com.naafiu.cafeshop.model.MenuItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryMenuRepository implements MenuRepository {
    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    public void seedDefaults() {
        save(new CoffeeBeverage("CF-101", "Classic Espresso", 3.00, 50, true, "Double Shot"));
        save(new CoffeeBeverage("CF-102", "Caffe Latte", 4.50, 45, true, "Steamed Milk"));
        save(new CoffeeBeverage("CF-103", "Cappuccino", 4.25, 40, true, "Foamed Milk"));
        save(new CoffeeBeverage("CF-104", "Caramel Macchiato", 5.00, 35, true, "Vanilla & Caramel"));
        save(new ColdDrink("CD-201", "Iced Americano", 3.75, 40, true, "Chilled 16oz"));
        save(new ColdDrink("CD-202", "Matcha Iced Latte", 5.25, 30, true, "Ceremonial Matcha"));
        save(new ColdDrink("CD-203", "Cold Brew Tonic", 4.75, 25, true, "Citrus Peel"));
        save(new BakeryItem("BK-301", "Butter Croissant", 3.50, 28, true, "Baked Fresh"));
        save(new BakeryItem("BK-302", "Chocolate Muffin", 3.25, 32, true, "Dark Chocolate"));
        save(new BakeryItem("BK-303", "Blueberry Cheesecake", 5.50, 18, true, "Chilled Slice"));
    }

    @Override
    public List<MenuItem> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public Optional<MenuItem> findByProductId(String productId) {
        if (productId == null) return Optional.empty();
        return Optional.ofNullable(items.get(productId.trim()));
    }

    @Override
    public void save(MenuItem item) {
        items.put(item.getProductId(), item);
    }

    @Override
    public boolean deleteByProductId(String productId) {
        return items.remove(productId) != null;
    }
}

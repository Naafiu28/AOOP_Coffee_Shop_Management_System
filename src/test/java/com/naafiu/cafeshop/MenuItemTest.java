package com.naafiu.cafeshop;

import com.naafiu.cafeshop.model.BakeryItem;
import com.naafiu.cafeshop.model.CoffeeBeverage;
import com.naafiu.cafeshop.model.ColdDrink;
import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuItemTest {

    @Test
    void subclassesExposePolymorphicCategoriesAndNotes() {
        MenuItem hot = new CoffeeBeverage("CF-1", "Mocha", 4.50, 10, true, "Dark Roast");
        MenuItem cold = new ColdDrink("CD-1", "Iced Tea", 3.00, 10, true, "Lemon 16oz");
        MenuItem bakery = new BakeryItem("BK-1", "Scone", 2.75, 10, true, "Morning Batch");

        assertEquals(MenuCategory.HOT_COFFEE, hot.getCategory());
        assertEquals(MenuCategory.COLD_DRINK, cold.getCategory());
        assertEquals(MenuCategory.BAKERY, bakery.getCategory());
        assertTrue(hot.getPreparationNote().contains("Serve hot"));
        assertTrue(cold.getPreparationNote().contains("Serve over ice"));
        assertTrue(bakery.getPreparationNote().contains("Warm on request"));
    }

    @Test
    void decrementingStockToZeroMarksItemUnavailable() {
        MenuItem item = new CoffeeBeverage("CF-2", "Cortado", 3.80, 2, true, "House");
        assertTrue(item.isAvailable());
        item.decrementStock(2);
        assertEquals(0, item.getStock());
        assertFalse(item.isAvailable());
    }

    @Test
    void constructorValidatesInputs() {
        assertThrows(IllegalArgumentException.class, () ->
                new CoffeeBeverage("", "Bad", 1.0, 1, true, "x"));
        assertThrows(IllegalArgumentException.class, () ->
                new CoffeeBeverage("ID-1", null, 1.0, 1, true, "x"));
        assertThrows(IllegalArgumentException.class, () ->
                new CoffeeBeverage("ID-2", "Neg Price", -1.0, 1, true, "x"));
        assertThrows(IllegalArgumentException.class, () ->
                new CoffeeBeverage("ID-3", "Neg Stock", 1.0, -5, true, "x"));
    }
}

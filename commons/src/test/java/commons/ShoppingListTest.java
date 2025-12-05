package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ShoppingListTest {

    private ShoppingList list;
    private ShoppingItem item1;
    private ShoppingItem item2;

    @BeforeEach
    void setup() {
        Ingredient flour = new Ingredient("flour", new NutritionalValue(1,2,3));
        Ingredient sugar = new Ingredient("sugar", new NutritionalValue(0,0,100));
        item1 = new ShoppingItem(flour, 300, Unit.Gram);
        item2 = new ShoppingItem(sugar, 3, Unit.Kilogram);
        list = new ShoppingList();
    }

    @Test
    void startsEmpty() {
        assertTrue(list.getItems().isEmpty());
    }

    @Test
    void addingItemsIncreasesSize() {
        list.addItem(item1);
        assertEquals(1, list.getItems().size());
        assertTrue(list.getItems().contains(item1));
    }

    @Test
    void removingItemsDecreasesSize() {
        list.addItem(item1);
        list.addItem(item2);
        list.removeItem(item1);
        assertEquals(1, list.getItems().size());
        assertFalse(list.getItems().contains(item1));
    }

    @Test
    void clearingRemovesItems() {
        list.addItem(item1);
        list.clear();
        assertTrue(list.getItems().isEmpty());
    }
}

package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class ShoppingItemTest {

    private Ingredient flour;
    private ShoppingItem item;

    @BeforeEach
    void setup() {
        NutritionalValue nv = new NutritionalValue(1, 2, 3);
        flour = new Ingredient("flour", nv);
        item = new ShoppingItem(flour, 67, Unit.Gram);
    }

    @Test
    void getterTest() {
        assertEquals(flour, item.getIngredient());
        assertEquals(67, item.getAmount());
        assertEquals(Unit.Gram, item.getUnit());
    }

    @Test
    void setterTest() {
        Ingredient sugar = new Ingredient("sugar", new NutritionalValue(0, 0, 100));
        item.setIngredient(sugar);
        item.setAmount(200);
        item.setUnit(Unit.Gram);

        assertEquals(sugar, item.getIngredient());
        assertEquals(200, item.getAmount());
        assertEquals(Unit.Gram, item.getUnit());
    }

    @Test
    void equalsTrueSameItem() {
        ShoppingItem same = new ShoppingItem(
                new Ingredient("flour", new NutritionalValue(1, 2, 3)),
                67,
                Unit.Gram
        );
        assertEquals(item, same);
        assertEquals(item.hashCode(), same.hashCode());
    }

    @Test
    void equalsFalseDifferentIngredient() {
        ShoppingItem other = new ShoppingItem(
                new Ingredient("sugar", new NutritionalValue(1, 2, 3)),
                67,
                Unit.Gram
        );
        assertNotEquals(item, other);
    }

    @Test
    void equalsFalseDifferentAmount() {
        ShoppingItem other = new ShoppingItem(flour, 300, Unit.Gram);
        assertNotEquals(item, other);
    }
}

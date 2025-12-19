package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientTest {

    @Test
    public void getNameTest() {
        NutritionalValue nutritionalValue = new NutritionalValue(10, 14, 4);
        Ingredient ingredient = new Ingredient("portocale", nutritionalValue);
        assertEquals("portocale", ingredient.getName());
    }

    @Test
    public void getKcalTest() {
        NutritionalValue nutritionalValue = new NutritionalValue(10, 10, 10);
        Ingredient ingredient = new Ingredient("portocale", nutritionalValue);
        double expectedKal = 170;
        assertEquals(expectedKal, ingredient.getKcal());
    }

    @Test
    public void equalsTestTrue() {
        NutritionalValue nutritionalValue1 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient1 = new Ingredient("portocale", nutritionalValue1);
        NutritionalValue nutritionalValue2 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient2 = new Ingredient("portocale", nutritionalValue2);
        assertTrue(ingredient1.equals(ingredient2));
    }

    @Test
    public void equalsSameTest() {
        NutritionalValue nutritionalValue1 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient1 = new Ingredient("portocale", nutritionalValue1);
        assertTrue(ingredient1.equals(ingredient1));
    }

    @Test
    public void equalsHashcode() {
        NutritionalValue nutritionalValue1 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient1 = new Ingredient("portocale", nutritionalValue1);
        NutritionalValue nutritionalValue2 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient2 = new Ingredient("portocale", nutritionalValue2);
        assertEquals(ingredient1.hashCode(), ingredient2.hashCode());
    }

    @Test
    public void notEqualsHashcode() {
        NutritionalValue nutritionalValue1 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient1 = new Ingredient("meow", nutritionalValue1);
        NutritionalValue nutritionalValue2 = new NutritionalValue(10, 14, 4);
        Ingredient ingredient2 = new Ingredient("pisici", nutritionalValue2);
        assertNotEquals(ingredient1.hashCode(), ingredient2.hashCode());
    }
}

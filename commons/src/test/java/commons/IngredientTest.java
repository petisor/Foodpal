package commons;


import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientTest {

    @Test
    public void testConstructorsSetters() {
        Ingredient ingredient = new Ingredient();

        Recipe recipe = new Recipe();
        NutritionalValue nv = new NutritionalValue(10, 10, 10);

        ingredient.setId(1L);
        ingredient.setName("apple");
        ingredient.setNutritionalValue(nv);

        Set<Recipe> recipeSet = new HashSet<>();
        recipeSet.add(recipe);
        ingredient.setRecipes(recipeSet);

        assertEquals(1L, ingredient.getId());
        assertEquals("apple", ingredient.getName());
        assertEquals(nv, ingredient.getNutritionalValue());
        assertEquals(recipeSet, ingredient.getRecipes());
    }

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
        double expectedKal = nutritionalValue.getFat() * 9 + nutritionalValue.getProtein() * 4 + nutritionalValue.getCarbohydrates() * 4;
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

    @Test
    public void testToString(){
        NutritionalValue nv=new NutritionalValue(10, 10, 10);
        Ingredient ingredient=new Ingredient("mar", nv);

        String result=ingredient.toString();
        assertTrue(result.contains("mar"));
        assertTrue(result.contains("Ingredient{"));

    }
}

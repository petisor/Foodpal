package client.scenes;

import commons.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

public class RecipeCloneTest {

    private HashMap<String, Recipe> recipeMap;

    @BeforeEach
    void setup() {
        recipeMap = new HashMap<>();
    }

    @Test
    void testManualCloneSingleRecipe() {
        Recipe original = new Recipe("Pancakes");
        original.setFavorite(true);

        // Manual clone
        Recipe clone = new Recipe(original.getTitle());
        clone.setFavorite(original.isFavorite());

        recipeMap.put(clone.getTitle(), clone);

        // Basic assertions
        assertTrue(recipeMap.containsKey("Pancakes"));
        Recipe retrieved = recipeMap.get("Pancakes");
        assertEquals(original.getTitle(), retrieved.getTitle());
        assertEquals(original.isFavorite(), retrieved.isFavorite());
        assertNotSame(original, retrieved);

        // Add ingredient and test cloning propagation
        NutritionalValue nv =  new NutritionalValue(1.0, 2.0, 50.0);
        Ingredient ingredient = new Ingredient("Flour", nv);
        RecipeIngredient ri=new RecipeIngredient(1,ingredient,Unit.Gram);
        original.addIngredient(ingredient,1,Unit.Gram);

        Recipe cloneWithIngredient = new Recipe(original.getTitle());
        cloneWithIngredient.setFavorite(original.isFavorite());
        for (RecipeIngredient i : original.getIngredients()) {
            Ingredient copy = new Ingredient(i.getIngredientName(), i.getNutritionalValue());
            cloneWithIngredient.addIngredient(copy,i.getAmount(),i.getUnit());
        }
        recipeMap.put(cloneWithIngredient.getTitle() + "_2", cloneWithIngredient);

        Recipe retrieved2 = recipeMap.get("Pancakes_2");
        assertEquals(original.getIngredients().size(), retrieved2.getIngredients().size());


        // Test multiple clones with same title
        Recipe clone3 = new Recipe(original.getTitle());
        clone3.setFavorite(false);
        recipeMap.put(clone3.getTitle() + "_3", clone3);

        Recipe retrieved3 = recipeMap.get("Pancakes_3");
        assertEquals(original.getTitle(), retrieved3.getTitle());
        assertNotSame(original, retrieved3);
        assertFalse(retrieved3.isFavorite());

        // Test map does not overwrite existing clones
        Recipe clone4 = new Recipe(original.getTitle());
        recipeMap.putIfAbsent(clone4.getTitle(), clone4);
        assertEquals(retrieved.getTitle(), recipeMap.get("Pancakes").getTitle());

        // Test map size
        assertEquals(3, recipeMap.size());

        // Verify all recipes in map
        for (String key : recipeMap.keySet()) {
            Recipe r = recipeMap.get(key);
            assertNotNull(r.getTitle());
        }

        // Test manual cloning with empty fields
        Recipe emptyRecipe = new Recipe("");
        Recipe cloneEmpty = new Recipe(emptyRecipe.getTitle());
        recipeMap.put("EmptyClone", cloneEmpty);
        assertEquals("", recipeMap.get("EmptyClone").getTitle());
    }
}

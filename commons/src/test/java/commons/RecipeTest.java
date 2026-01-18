package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeTest {

    private Recipe recipe;

    @BeforeEach
    void setup() {
        recipe = new Recipe(
                "Cake",
                "A simple cake recipe",
                "Alice"
        );
        recipe.setId(1);
    }

    @Test
    void constructorCheck() {
        Recipe r = new Recipe(
                "Pudding",
                "vanilla pudding",
                "Bob"
        );
        r.setId(10);

        assertEquals(10, r.getId());
        assertEquals("Pudding", r.getTitle());
        assertEquals("vanilla pudding", r.getDescription());
        assertEquals("Bob", r.getCreatedBy());
        assertFalse(r.isFavorite());
    }

    @Test
    void testEqualsDifferentId() {
        Recipe other = new Recipe(
                "Cake",
                "A simple cake recipe",
                "Alice"
        );
        other.setId(2);

        assertNotEquals(recipe, other);
    }

    @Test
    void testEqualsDifferentTitle() {
        Recipe other = new Recipe(
                "NotCake",
                "A simple cake recipe",
                "Alice"
        );
        other.setId(1);

        assertNotEquals(recipe, other);
    }

    @Test
    void testEqualsDifferentDescription() {
        Recipe other = new Recipe(
                "Cake",
                "Different description",
                "Alice"
        );
        other.setId(1);

        assertNotEquals(recipe, other);
    }

    @Test
    void testEqualsDifferentPublicStatus() {
        Recipe other = new Recipe(
                "Cake",
                "A simple cake recipe",
                "Alice"
        );
        other.setId(1);

        assertEquals(recipe, other);
    }

    @Test
    void testDownloadsWritesFile() throws IOException {
        // Create temp directory to act as fake "home"
        File tempDir = Files.createTempDirectory("testHome").toFile();
        System.setProperty("user.home", tempDir.getAbsolutePath());

        File downloadsDir = new File(tempDir, "Downloads");
        assertTrue(downloadsDir.mkdirs() || downloadsDir.exists(),
                "Downloads folder should exist");

        recipe.saveToDownloads();

        File expectedFile = new File(downloadsDir, "Cake.txt");
        assertTrue(expectedFile.exists(), "Recipe file should be created");

        String content = Files.readString(expectedFile.toPath());
        assertTrue(content.contains("Cake"));
        assertTrue(content.contains("A simple cake recipe"));
    }

    @Test
    void testScalingAffectsNutritionalValues() {
        Ingredient flour = new Ingredient("Flour", new NutritionalValue(1,2,3));
        Ingredient sugar = new Ingredient("Sugar", new NutritionalValue(2,4,6));
        recipe.addIngredient(flour,100,Unit.Gram);
        recipe.addIngredient(sugar,100,Unit.Gram);

        recipe.setScaleFactor(2.0);
        recipe.setServings(2);

        NutritionalValue scaled = recipe.getScaledNutritionalValue();

        assertEquals(3.0, scaled.getFat());
        assertEquals(6.0, scaled.getProtein());
        assertEquals(9.0, scaled.getCarbohydrates());
    }

    @Test
    void testResetScalingRestoresDefaults() {
        recipe.setScaleFactor(3.5);
        recipe.setServings(4);
        recipe.resetScaling();

        assertEquals(1.0, recipe.getScaleFactor());
        assertEquals(1, recipe.getServings());
    }

    @Test
    void testScaledNutritionalValueHandlesNoIngredients() {
        NutritionalValue result = recipe.getScaledNutritionalValue();
        assertEquals(0, result.getFat());
        assertEquals(0, result.getProtein());
        assertEquals(0, result.getCarbohydrates());
    }
}

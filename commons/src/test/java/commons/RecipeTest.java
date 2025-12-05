package commons;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class RecipeTest {

    private Recipe recipe;

    @BeforeEach
    void setup() {
        recipe = new Recipe(
                "Cake",
                "A simple cake recipe",
                true,
                "Alice"
        );
        recipe.setId(1);
    }

    @Test
    void constructorCheck() {
        Recipe r = new Recipe(
                "Pudding",
                "vanilla pudding",
                false,
                "Bob"
        );
        r.setId(10);

        assertEquals(10, r.getId());
        assertEquals("Pudding", r.getTitle());
        assertEquals("vanilla pudding", r.getDescription());
        assertFalse(r.isPublic());
        assertEquals("Bob", r.getCreatedBy());
        assertFalse(r.isFavorite());
    }

    @Test
    void testEqualsDifferentId() {
        Recipe other = new Recipe(
                "Cake",
                "A simple cake recipe",
                true,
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
                true,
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
                true,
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
                false,
                "Alice"
        );
        other.setId(1);

        assertNotEquals(recipe, other);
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
}

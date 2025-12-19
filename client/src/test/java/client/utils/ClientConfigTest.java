package client.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientConfigTest {

    private ClientConfig config;

    @BeforeEach
    void setUp() {
        config = new ClientConfig();
    }

    @Test
    void testAddFavorite() {
        config.addFavorite(150);
        assertTrue(config.isFavorite(150));
    }

    @Test
    void testRemoveFavorite() {
        config.addFavorite(150);
        config.removeFavorite(150);
        assertFalse(config.isFavorite(150));
    }

    @Test
    void testNoDuplicates() {
        config.addFavorite(150);
        config.addFavorite(150);
        assertEquals(1, config.getFavoriteRecipeIds().size());
    }
}
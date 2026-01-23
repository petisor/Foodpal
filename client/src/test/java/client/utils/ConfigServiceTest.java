package client.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class ConfigServiceTest {

    private ConfigService service;
    private final String FILE_NAME = "client_config.json";

    @BeforeEach
    void setUp() {
        // Make sure other tests don't affect this one
        System.clearProperty("foodpal.cfg");

        new File(FILE_NAME).delete();
        service = new ConfigService();
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("foodpal.cfg");
        new File(FILE_NAME).delete();
    }

    @Test
    void saveConfig() {
        service.toggleFavorite(150);
        assertTrue(service.getConfig().isFavorite(150));

        ConfigService newService = new ConfigService();
        assertTrue(newService.getConfig().isFavorite(150));
    }

    @Test
    void toggleFavorite() {
        boolean result = service.toggleFavorite(150);
        assertTrue(result);
        assertTrue(service.getConfig().isFavorite(150));

        result = service.toggleFavorite(150);
        assertFalse(result);
        assertFalse(service.getConfig().isFavorite(150));
    }
}

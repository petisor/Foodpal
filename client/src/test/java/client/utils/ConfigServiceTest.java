package client.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class ConfigServiceTest {

    private ConfigService service;
    private String FILE_NAME = "client_config.json";

    @BeforeEach
    void setUp() {
        new File(FILE_NAME).delete();
        service = new ConfigService();
    }

    @AfterEach
    void tearDown() {
        // I just learned about this, this runs after each test
        // so we delete and recrate the file again and again
        // just to make sure everything works
        new File(FILE_NAME).delete();
    }

    @Test
    void saveConfig() {
        service.toggleFavorite(150);
        assertTrue(service.getConfig().isFavorite(150));

        // this simulates restarting the application
        ConfigService newService = new ConfigService();
        // it should stay favorited
        assertTrue(newService.getConfig().isFavorite(150));
    }

    @Test
    void toggleFavorite() {
        // it is false initially and when we toggle it, it should return true
        boolean result = service.toggleFavorite(150);
        assertTrue(result);
        assertTrue(service.getConfig().isFavorite(150));

        // this then removes it, hence it should be false
        result = service.toggleFavorite(150);
        assertFalse(result);
        assertFalse(service.getConfig().isFavorite(150));
    }
}
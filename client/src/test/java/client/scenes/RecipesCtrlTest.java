package client.scenes;

import client.utils.ClientConfig;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import commons.Recipe;
import javafx.application.Platform;
import javafx.scene.control.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class RecipesCtrlTest {

    private RecipesCtrl ctrl;

    // Fake stuff instead of mocks
    private ServerUtils fakeServer;
    private ConfigService fakeConfigService;
    private ClientConfig myConfig;

    private ListView<Recipe> list;

    // I tried with mockito, but I wasn't able to get it working
    @BeforeAll
    static void init() {

        //There was a problem with the pipeline
        // it got stuck at building, so I used
        // an AI to try to debug it. It starts from here
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.verbose", "true");
        System.setProperty("java.awt.headless", "true");
        // to here.

        try {
            Platform.startup(() -> {});
        } catch (Exception e) {
            // ignore
        }
    }

    @AfterAll
    static void tearDown() {
        Platform.exit();
        System.exit(0);
    }

    @BeforeEach
    void setup() throws Exception {
        myConfig = new ClientConfig();
        myConfig.setFavoriteRecipeIds(new HashSet<>());

        fakeConfigService = new ConfigService() {
            @Override
            public ClientConfig getConfig() {
                return myConfig;
            }

            @Override
            public boolean toggleFavorite(long id) {
                if (myConfig.isFavorite(id)) {
                    myConfig.removeFavorite(id);
                    return false;
                } else {
                    myConfig.addFavorite(id);
                    return true;
                }
            }

            @Override
            public void saveConfig() {
                // Dont save to file
            }
        };

        // Basic fake server
        fakeServer = new ServerUtils() {
            @Override
            public ArrayList<Recipe> getAllRecipesFromDatabase() {
                // return nothing by default
                return new ArrayList<>();
            }
        };

        // Passing nulls for the things that don't matter
        ctrl = new RecipesCtrl(null, fakeServer, null, null, fakeConfigService);

        // Inject the javafx fields
        list = new ListView<>();
        inject("recipeList", list);
        inject("searchField", new TextField());
        inject("language", new MenuButton("English"));
        inject("recipeName", new Label());
        inject("ingredientList", new ListView<String>());
        inject("preparationList", new ListView<String>());
    }

    @Test
    void testFaving() throws Exception {
        Recipe r = new Recipe("Pizza", "Yum", "Mario");
        r.setId(10L);
        r.setFavorite(false);

        list.getItems().add(r);
        list.getSelectionModel().select(r);

        callMethod("clickToggleFavorite");

        assertTrue(r.isFavorite());
        assertTrue(myConfig.isFavorite(10L));
    }

    @Test
    void testUnfaving() throws Exception {
        Recipe r = new Recipe("Soup", "Hot", "Luigi");
        r.setId(20L);
        r.setFavorite(true);

        myConfig.addFavorite(20L);

        list.getItems().add(r);
        list.getSelectionModel().select(r);

        callMethod("clickToggleFavorite");

        assertFalse(r.isFavorite());
        assertFalse(myConfig.isFavorite(20L));
    }

    @Test
    void testRefreshStars() throws Exception {
        Recipe r1 = new Recipe("Pizza", "Desc", "Me");
        r1.setId(1L);
        Recipe r2 = new Recipe("Burger", "Desc", "Me");
        r2.setId(2L);

        // Make a special server just for this test
        fakeServer = new ServerUtils() {
            @Override
            public ArrayList<Recipe> getAllRecipesFromDatabase() {
                ArrayList<Recipe> data = new ArrayList<>();
                data.add(r1);
                data.add(r2);
                return data;
            }
        };

        ctrl = new RecipesCtrl(null, fakeServer, null, null, fakeConfigService);
        // A new injection is needed because it is a new controller
        inject("recipeList", list);
        inject("searchField", new TextField());
        inject("language", new MenuButton("English"));
        inject("recipeName", new Label());
        inject("ingredientList", new ListView<String>());
        inject("preparationList", new ListView<String>());

        // Only r2 is fav
        myConfig.addFavorite(2L);

        callMethod("clickRefresh");

        assertFalse(list.getItems().get(0).isFavorite());
        assertTrue(list.getItems().get(1).isFavorite());
    }

    // Helpers
    private void inject(String name, Object val) throws Exception {
        Field f = RecipesCtrl.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(ctrl, val);
    }

    private void callMethod(String name) throws Exception {
        var m = RecipesCtrl.class.getDeclaredMethod(name);
        m.setAccessible(true);
        m.invoke(ctrl);
    }
}
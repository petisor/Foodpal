package client.scenes;

import client.utils.ClientConfig;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import commons.Recipe;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class RecipesCtrlTest {

    private RecipesCtrl ctrl;

    private ServerUtils fakeServer;
    private ConfigService fakeConfigService;
    private ClientConfig myConfig;

    private ListView<Recipe> list;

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
                // don't write files in tests
            }
        };

        fakeServer = new ServerUtils() {
            @Override
            public ArrayList<Recipe> getAllRecipesFromDatabase() {
                return new ArrayList<>();
            }
        };

        ctrl = new RecipesCtrl(null, fakeServer, null, null, null, fakeConfigService, null);

        list = new ListView<>();
        inject("recipeList", list);
        inject("searchField", new TextField());
        inject("language", new MenuButton("English"));
        inject("recipeName", new Label());
        inject("ingredientList", new ListView<>());
        inject("preparationList", new ListView<>());
        inject("favButton", new Button("☆"));
    }

    @Test
    void testFaving() throws Exception {
        Recipe r = new Recipe("Pizza");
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
        Recipe r = new Recipe("Soup");
        r.setId(20L);
        r.setFavorite(true);

        myConfig.addFavorite(20L);

        list.getItems().add(r);
        list.getSelectionModel().select(r);

        callMethod("clickToggleFavorite");

        assertFalse(r.isFavorite());
        assertFalse(myConfig.isFavorite(20L));
    }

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

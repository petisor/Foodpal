package client.scenes;

import client.utils.ConfigService;
import client.utils.ServerUtils;
import commons.Recipe;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class Edit_Update_RecipeCtrlTest extends ApplicationTest {

    private Edit_Update_RecipeCtrl controller;

    private static class NoNetworkEditCtrl extends Edit_Update_RecipeCtrl {
        NoNetworkEditCtrl(ServerUtils server, ConfigService configService) {
            super(server, configService);
        }

        @Override
        public void UpdateRecipe(Recipe recipe, java.util.ResourceBundle resourceBundle) {
            // avoid network calls in tests
        }
    }

    @Override
    public void start(Stage stage) {
        System.setProperty("foodpal.cfg", "build/test-client-config.json");
        controller = new NoNetworkEditCtrl(new ServerUtils(), new ConfigService());

        stage.setScene(new Scene(new StackPane(), 200, 200));
        stage.show();
    }

    @Test
    void testEditRecipeDialog() {
        Recipe recipe = new Recipe("Old Title");
        recipe.setId(1L);
        recipe.setLanguage("en");
        recipe.setMealType(Recipe.MealType.ANY);
        recipe.setFavorite(false);

        AtomicReference<Recipe> resultRef = new AtomicReference<>();

        Platform.runLater(() -> resultRef.set(controller.editRecipe(recipe, null)));
        WaitForAsyncUtils.waitForFxEvents();

        TextField titleField = lookup((TextField t) -> "Title".equals(t.getPromptText())).query();
        clickOn(titleField);
        eraseText(titleField.getText().length());
        write("New Title");

        ComboBox<String> languageField = lookup((ComboBox<?> cb) ->
                cb.getPromptText() != null && cb.getPromptText().equals("Select language")
        ).queryAs(ComboBox.class);

        clickOn(languageField);
        clickOn("nl");

        ComboBox<?> mealTypeField = lookup((ComboBox<?> cb) ->
                cb.getPromptText() != null && cb.getPromptText().equals("Select meal type"))
                .queryAs(ComboBox.class);

        clickOn(mealTypeField);
        clickOn("DINNER");

        clickOn("OK");
        WaitForAsyncUtils.waitForFxEvents();

        Recipe result = resultRef.get();
        assertNotNull(result);
        assertEquals("New Title", result.getTitle());
        assertEquals("nl", result.getLanguage());
        assertEquals(Recipe.MealType.DINNER, result.getMealType());
    }
}

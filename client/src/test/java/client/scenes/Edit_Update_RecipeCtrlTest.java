package client.scenes;

import commons.Recipe;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import client.utils.ConfigService;
import client.utils.ServerUtils;


import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class
Edit_Update_RecipeCtrlTest extends ApplicationTest {

    private Edit_Update_RecipeCtrl controller;
    private Recipe recipe;

    class TestEditUpdateRecipeCtrl extends Edit_Update_RecipeCtrl {

        TestEditUpdateRecipeCtrl(ServerUtils server, ConfigService configService) {
            super(server, configService);
        }

        @Override
        public void UpdateRecipe(Recipe recipe, ResourceBundle resourceBundle) {
            // prevent DB call
        }
    }


    @Override
    public void start(Stage stage) {
        controller = new TestEditUpdateRecipeCtrl(new ServerUtils(), new ConfigService());
        recipe = new Recipe();
        recipe.setTitle("Old Title");

        recipe.setFavorite(false);
        recipe.setLanguage("English");

        stage.setScene(new Scene(new Label("Dummy"), 200, 100));
        stage.show();
    }

    @Test
    void testEditRecipeDialog() {
        FxRobot robot=new FxRobot();
        Platform.runLater(() -> controller.editRecipe(recipe, null));
        WaitForAsyncUtils.waitForFxEvents();


        TextField titleField = robot.lookup(".text-field").nth(0).query();
        TextArea descField = robot.lookup(".text-area").query();
        TextField createdByField = robot.lookup(".text-field").nth(1).query();
        CheckBox favouriteField = robot.lookup(".check-box").query();
        ComboBox<?> languageField = robot.lookup(".combo-box").query();

        robot.clickOn(titleField).eraseText(titleField.getText().length()).write("New Title");
        robot.clickOn(favouriteField);
        robot.clickOn(languageField).clickOn("Dutch");

        robot.clickOn("OK");

        assertEquals("New Title", recipe.getTitle());
        assertTrue(recipe.isFavorite());
        assertEquals("Dutch", recipe.getLanguage());
    }
}

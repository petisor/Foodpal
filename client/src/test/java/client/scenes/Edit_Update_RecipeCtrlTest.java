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

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class Edit_Update_RecipeCtrlTest extends ApplicationTest {

    private Edit_Update_RecipeCtrl controller;
    private Recipe recipe;

    class TestEditUpdateRecipeCtrl extends Edit_Update_RecipeCtrl {
        @Override
        public void UpdateRecipe(Recipe recipe) {
            // prevent DB call
        }
    }

    @Override
    public void start(Stage stage) {
        controller = new TestEditUpdateRecipeCtrl();
        recipe = new Recipe();
        recipe.setTitle("Old Title");
        recipe.setDescription("Old Description");
        recipe.setCreatedBy("Alice");
        recipe.setFavorite(false);
        recipe.setLanguage("English");

        stage.setScene(new Scene(new Label("Dummy"), 200, 100));
        stage.show();
    }

    @Test
    void testEditRecipeDialog() {
        FxRobot robot=new FxRobot();
        Platform.runLater(() -> controller.editRecipe(recipe));
        WaitForAsyncUtils.waitForFxEvents();


        TextField titleField = robot.lookup(".text-field").nth(0).query();
        TextArea descField = robot.lookup(".text-area").query();
        TextField createdByField = robot.lookup(".text-field").nth(1).query();
        CheckBox favouriteField = robot.lookup(".check-box").query();
        ComboBox<?> languageField = robot.lookup(".combo-box").query();

        robot.clickOn(titleField).eraseText(titleField.getText().length()).write("New Title");
        robot.clickOn(descField).eraseText(descField.getText().length()).write("New Description");
        robot.clickOn(favouriteField);
        robot.clickOn(createdByField).eraseText(createdByField.getText().length()).write("Bob");
        robot.clickOn(languageField).clickOn("Dutch");

        robot.clickOn("OK");

        assertEquals("New Title", recipe.getTitle());
        assertEquals("New Description", recipe.getDescription());
        assertEquals("Bob", recipe.getCreatedBy());
        assertTrue(recipe.isFavorite());
        assertEquals("Dutch", recipe.getLanguage());
    }
}

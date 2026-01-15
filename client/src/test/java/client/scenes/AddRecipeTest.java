package client.scenes;

import commons.Recipe;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class AddRecipeTest extends ApplicationTest {

    private Add_Del_RecipeCtrl controller;

    class TestAddDelRecipeCtrl extends Add_Del_RecipeCtrl {
        @Override
        public void sendPost(Recipe recipe) {
            //ignores database
        }

        @Override
        public void deleteRecipe(long recipe_id) {
            //ignores delete
        }
    }

    @Override
    public void start(Stage stage) {
        controller = new TestAddDelRecipeCtrl();


        stage.setScene(new Scene(new TextField("dummy"), 200, 100));
        stage.show();
    }

    @Test
    void testAddRecipeDialog() {
        FxRobot robot=new FxRobot();


        Recipe[] dialogResult = new Recipe[1];
        Platform.runLater(() -> dialogResult[0] = controller.addRecipeDetails());
        WaitForAsyncUtils.waitForFxEvents();

        TextField titleField = robot.lookup((TextField t) -> "Title".equals(t.getPromptText())).query();
        TextArea descField = robot.lookup((TextArea t) -> "Description".equals(t.getPromptText())).query();
        TextField createdByField = robot.lookup((TextField t) -> "Your name".equals(t.getPromptText())).query();


        robot.clickOn(titleField).eraseText(titleField.getText().length()).write("Test Recipe");
        robot.clickOn(descField).eraseText(descField.getText().length()).write("Delicious test description");
        robot.clickOn(createdByField).eraseText(createdByField.getText().length()).write("Someone");

        robot.clickOn(".combo-box").clickOn("Dutch");

        robot.clickOn(".check-box");

        robot.clickOn("OK");

        Recipe result = dialogResult[0];

        assertNotNull(result);
        assertEquals("Test Recipe", result.getTitle());
        assertEquals("Delicious test description", result.getDescription());
        assertEquals("Someone", result.getCreatedBy());
        assertEquals("Dutch", result.getLanguage());
        assertTrue(result.isFavorite());
    }
}

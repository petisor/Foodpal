package client.scenes;

import commons.Recipe;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import client.utils.ConfigService;
import client.utils.ServerUtils;


import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class AddRecipeTest extends ApplicationTest {

    private Add_Del_RecipeCtrl controller;


    class TestAddDelRecipeCtrl extends Add_Del_RecipeCtrl {

        TestAddDelRecipeCtrl(ServerUtils server, ConfigService configService) {
            super(server, configService);
        }
    }

    @Override
    public void start(Stage stage) {
        controller = new TestAddDelRecipeCtrl(new ServerUtils(), new ConfigService());
        stage.setScene(new Scene(new TextField("dummy"), 200, 100));
        stage.show();
    }

    @Test
    void testAddRecipeDialog() {
        FxRobot robot = new FxRobot();

        Set<String> existingTitles = new HashSet<>();

        Recipe[] dialogResult = new Recipe[1];
        Platform.runLater(() -> dialogResult[0] = controller.addRecipeDetails(null));
        WaitForAsyncUtils.waitForFxEvents();

        TextField titleField = robot.lookup((TextField t) -> "Title".equals(t.getPromptText())).query();
        robot.clickOn(titleField).eraseText(titleField.getText().length()).write("Test Recipe");

        ComboBox<String> languageField = robot.lookup(".combo-box").queryAs(ComboBox.class);
        robot.clickOn(languageField).clickOn("Dutch");

        robot.clickOn(".check-box");

        ComboBox<?> mealTypeField = robot.lookup((ComboBox<?> cb) -> cb.getPromptText() != null && cb.getPromptText().equals("Select meal type")).queryAs(ComboBox.class);
        robot.clickOn(mealTypeField).clickOn("DINNER");

        robot.clickOn("OK");

        Recipe result = dialogResult[0];

        assertNotNull(result);
        assertEquals("Test Recipe", result.getTitle());
        assertEquals("Dutch", result.getLanguage());
        assertTrue(result.isFavorite());
        assertEquals(Recipe.MealType.DINNER, result.getMealType());
    }
}

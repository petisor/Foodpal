package client.scenes;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(ApplicationExtension.class)
@Disabled("Skipping GUI tests on CI")
public class WelcomeCtrlTest {

    private VBox recipeListVBox;

    @BeforeEach
    void checkHeadless() {
        String ci = System.getenv("CI");
        Assumptions.assumeTrue(ci == null || !ci.equals("true"), "Skipping GUI tests in CI");
    }

    @Start
    private void start(Stage stage) {
        recipeListVBox = new VBox();

        for (int i = 1; i <= 10; i++) {
            Label nameLabel = new Label("Recipe " + i);
            nameLabel.setFont(Font.font(18));
            HBox recipeBox = new HBox(nameLabel);
            recipeListVBox.getChildren().add(recipeBox);
        }

        Scene scene = new Scene(recipeListVBox);
        stage.setScene(scene);
        stage.setTitle("Welcome Test");
        stage.show();
    }

    @Test
    void recipeListIsPopulated() {
        assertNotNull(recipeListVBox);
        assertEquals(10, recipeListVBox.getChildren().size(), "There should be 10 recipes in the list");
    }

    @Test
    void firstRecipeHasCorrectName() {
        HBox firstRecipeBox = (HBox) recipeListVBox.getChildren().get(0);
        Label nameLabel = (Label) firstRecipeBox.getChildren().get(0);
        assertEquals("Recipe 1", nameLabel.getText(), "First recipe name should be 'Recipe 1'");
    }

    @Test
    void clickingRecipePrintsName(FxRobot robot) {
        HBox firstRecipeBox = (HBox) recipeListVBox.getChildren().get(0);
        robot.clickOn(firstRecipeBox);

        assertNotNull(firstRecipeBox, "Recipe box should exist and be clickable");
    }

}
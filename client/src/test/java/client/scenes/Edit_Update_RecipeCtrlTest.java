package client.scenes;

import commons.Recipe;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;

class EditUpdateRecipeCtrlTest extends ApplicationTest {

    private Edit_Update_RecipeCtrl ctrl;

    @Override
    public void start(Stage stage) {
        ctrl = new Edit_Update_RecipeCtrl();
    }

    @Test
    void editRecipe_updatesRecipe_whenOkClicked() {
        Recipe recipe = new Recipe("Old title", "Old desc", "Old user");
        recipe.setFavorite(false);

        new Thread(() -> ctrl.editRecipe(recipe)).start();

        sleep(500);


        clickOn(".text-field").write("New title");
        clickOn(".text-area").write("New description");
        clickOn(".check-box");
        clickOn((Node) lookupButton("OK"));


        assertEquals("New title", recipe.getTitle());
        assertEquals("New description", recipe.getDescription());
        assertTrue(recipe.isFavorite());
    }

    private Button lookupButton(String text) {
        return lookup(".button")
                .queryAllAs(Button.class)
                .stream()
                .filter(b -> b.getText().equals(text))
                .findFirst()
                .orElseThrow();
    }
}

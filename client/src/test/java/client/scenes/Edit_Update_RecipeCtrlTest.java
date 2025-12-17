//package client.scenes;
//
//import commons.Recipe;
//import javafx.scene.control.Button;
//import javafx.stage.Stage;
//import org.junit.jupiter.api.Test;
//import org.testfx.framework.junit5.ApplicationTest;
//import org.testfx.api.FxToolkit;
//import org.testfx.util.WaitForAsyncUtils;
//
//import java.util.concurrent.TimeoutException;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class Edit_Update_RecipeCtrlTest extends ApplicationTest {
//
//    private Edit_Update_RecipeCtrl ctrl;
//
//    @Override
//    public void start(Stage stage) {
//        // No need to attach a scene, just initialize the controller
//        ctrl = new Edit_Update_RecipeCtrl();
//    }
//
//    @Test
//    void editRecipe_updatesRecipe_whenOkClicked() throws TimeoutException {
//        Recipe recipe = new Recipe("Old title", "Old desc", "Old user");
//        recipe.setFavorite(false);
//
//        // Open the dialog on the JavaFX thread
//        FxToolkit.setupFixture(() -> ctrl.editRecipe(recipe));
//
//        WaitForAsyncUtils.waitForFxEvents();
//
//        // Interact with the dialog controls
//        clickOn(".text-field").eraseText(100).write("New title");
//        clickOn(".text-area").eraseText(100).write("New description");
//        clickOn(".check-box");
//        clickOn(lookupButton("OK"));
//
//        // Check that the recipe was updated
//        assertEquals("New title", recipe.getTitle());
//        assertEquals("New description", recipe.getDescription());
//        assertTrue(recipe.isFavorite());
//    }
//
//    /** Helper to find dialog buttons */
//    private Button lookupButton(String text) {
//        return lookup(".button")
//                .queryAllAs(Button.class)
//                .stream()
//                .filter(b -> text.equals(b.getText()))
//                .findFirst()
//                .orElseThrow(() -> new RuntimeException("Button not found: " + text));
//    }
//}

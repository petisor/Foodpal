//package client.scenes;
//
//import commons.Recipe;
//import javafx.fxml.FXMLLoader;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.stage.Stage;
//import org.junit.jupiter.api.Test;
//import org.testfx.framework.junit5.ApplicationTest;
//import org.testfx.util.WaitForAsyncUtils;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class Edit_Update_RecipeCtrlTest extends ApplicationTest {
//
//    private Edit_Update_RecipeCtrl ctrl;
//
//    @Override
//    public void start(Stage stage) throws Exception {
//        FXMLLoader loader = new FXMLLoader(
//                getClass().getResource("/client/scenes/Edit_Update_Recipe.fxml")
//        );
//
//        Parent root = loader.load();
//        ctrl = loader.getController();
//
//        stage.setScene(new Scene(root));
//        stage.show();
//    }
//
//    @Test
//    void editRecipe_updatesRecipe_whenOkClicked() {
//        Recipe recipe = new Recipe("Old title", "Old desc", "Old user");
//        recipe.setFavorite(false);
//
//        interact(() -> ctrl.editRecipe(recipe));
//
//        WaitForAsyncUtils.waitForFxEvents();
//
//        clickOn("#titleField").eraseText(50).write("New title");
//        clickOn("#descriptionArea").eraseText(50).write("New description");
//        clickOn("#favoriteCheckBox");
//
//        clickOn("OK");
//
//        assertEquals("New title", recipe.getTitle());
//        assertEquals("New description", recipe.getDescription());
//        assertTrue(recipe.isFavorite());
//    }
//}
//

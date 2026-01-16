package client.scenes;

import commons.*;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class RecipeToShoppingTest extends ApplicationTest {

    private RecipeToShoppingOverviewCtrl controller;
    private ShoppingListCtrl shoppingListCtrl;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/client/scenes/RecipeToShopping.fxml")
        );

        Parent root = loader.load();
        controller = loader.getController();

        shoppingListCtrl = new ShoppingListCtrl();
        controller.setShoppingListCtrl(shoppingListCtrl);

        stage.setScene(new Scene(root));
        stage.show();
    }

    @BeforeEach
    void setupRecipe() {
        Recipe recipe = new Recipe();
        recipe.setTitle("Test Recipe");

        Ingredient flour = new Ingredient("Flour", new NutritionalValue(0,0,0));
        Ingredient sugar = new Ingredient("Sugar", new NutritionalValue(0,0,0));

        recipe.setIngredients(java.util.List.of(flour, sugar));
        interact(() -> controller.setRecipe(recipe));
    }

    @Test
    void ingredientsAreDisplayed() {
        assertEquals(2, lookup(".list-view").queryListView().getItems().size());
    }

    @Test
    void addIngredientWorks() {
        clickOn("#addIngredientBtn");

        clickOn(".text-field");
        write("Milk");

        clickOn(".text-field");
        write("1");

        clickOn("OK");

        assertTrue(
                lookup(".list-view").queryListView()
                        .getItems().toString().contains("Milk")
        );
    }

    @Test
    void editIngredientWorks() {
        clickOn(".list-cell");
        clickOn("#editAmount");
        WaitForAsyncUtils.waitForFxEvents();

        clickOn(".text-field");
        write("3");

        clickOn("#edit-unit-choice");
        type(KeyCode.DOWN);
        type(KeyCode.ENTER);

        clickOn("OK");

        ListView<String> listView =
                lookup(".list-view").queryListView();

        boolean found1 = listView.getItems()
                .stream()
                .anyMatch(item -> item.contains("3"));
        boolean found2 = listView.getItems()
                .stream()
                .anyMatch(item -> item.contains("kg"));

        assertTrue(found1 && found2);
    }

    @Test
    void removeIngredientWorks() {
        clickOn(".list-cell");
        clickOn("#removeIngredientBtn");

        assertEquals(1,
                lookup(".list-view").queryListView().getItems().size()
        );
    }

    @Test
    void confirmAddsItemsToShoppingList() {
        clickOn("#confirmBtn");

        assertEquals(2, shoppingListCtrl.getShoppingList().getItems().size());
    }
}

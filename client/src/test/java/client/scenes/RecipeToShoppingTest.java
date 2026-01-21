package client.scenes;

import commons.*;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;
@Disabled("Skipping GUI tests on CI")
public class RecipeToShoppingTest extends ApplicationTest {

    private RecipeToShoppingOverviewCtrl controller;
    private ShoppingListCtrl mockShoppingListCtrl;

    @Override
    public void start(Stage stage) throws Exception {
        controller = new RecipeToShoppingOverviewCtrl();

        VBox root = new VBox();
        controller.ingredientsListView = new ListView<>();
        controller.addIngredientBtn = new Button();
        controller.removeIngredientBtn = new Button();
        controller.confirmBtn = new Button();
        controller.cancelBtn = new Button();
        controller.editAmount = new Button();

        root.getChildren().addAll(
                controller.ingredientsListView,
                controller.addIngredientBtn,
                controller.removeIngredientBtn,
                controller.confirmBtn,
                controller.cancelBtn,
                controller.editAmount
        );

        controller.initialize(null , null);
        mockShoppingListCtrl = new ShoppingListCtrl();
        controller.setShoppingListCtrl(mockShoppingListCtrl);

        stage.setScene(new Scene(root, 400, 300));
        stage.show();
    }

    @BeforeEach
    public void setup() {
        controller.getShoppingList().clear();
    }

    @Test
    void testAddIngredient() {
        FxRobot robot=new FxRobot();

        javafx.application.Platform.runLater(() -> {
            controller.addIngredientBtn.fire();
        });

        Ingredient ingredient = new Ingredient("Tomato", new NutritionalValue(0,0,0));
        ShoppingItem item = new ShoppingItem(ingredient, 2, Unit.Gram);
        controller.getShoppingList().add(item);
        controller.refreshListView();

        assertEquals(1, controller.getShoppingList().size());
        assertTrue(controller.getShoppingList().get(0).getIngredient().getName().equals("Tomato"));
    }

    @Test
    void testRemoveIngredient() {
        FxRobot robot = new FxRobot();

        Ingredient ingredient = new Ingredient("Salt", new NutritionalValue(0,0,0));
        ShoppingItem item = new ShoppingItem(ingredient, 1, Unit.Gram);

        robot.interact(() -> {

            controller.getShoppingList().add(item);

            controller.ingredientItems.add(item.toString());


            controller.refreshListView();

            controller.ingredientsListView.getSelectionModel().select(0);

            controller.removeIngredientBtn.fire();
        });

        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(0, controller.getShoppingList().size());
    }


    @Test
    void testEditIngredientAmount() {
        Ingredient ingredient = new Ingredient("Sugar", new NutritionalValue(0,0,0));
        ShoppingItem item = new ShoppingItem(ingredient, 5, Unit.Gram);
        controller.getShoppingList().add(item);
        controller.refreshListView();

        item.setAmount(10);
        controller.refreshListView();

        assertEquals(10, controller.getShoppingList().get(0).getAmount());
    }

    @Test
    void testConfirmAddsToShoppingListCtrl() {
        Platform.runLater(() -> {
            Ingredient ingredient = new Ingredient("Butter", new NutritionalValue(0,0,0));
            ShoppingItem item = new ShoppingItem(ingredient, 3, Unit.Gram);
            controller.getShoppingList().add(item);
            controller.refreshListView();

            controller.confirm();
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(1, mockShoppingListCtrl.getShoppingList().getItems().size());
        assertEquals("Butter", mockShoppingListCtrl.getShoppingList().getItems().get(0).getIngredient().getName());
    }
}

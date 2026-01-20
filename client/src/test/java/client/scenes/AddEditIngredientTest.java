package client.scenes;

import client.utils.ServerUtils;
import commons.Ingredient;
import commons.NutritionalValue;
import commons.RecipeIngredient;
import commons.Unit;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@Disabled
public class AddEditIngredientTest extends ApplicationTest {

    private Add_Del_IngredientCtrl controller;


    private static class FakeServerUtils extends ServerUtils {
        private final ArrayList<Ingredient> db = new ArrayList<>();

        public FakeServerUtils() {
            Ingredient sugar = new Ingredient("Sugar",
                    new NutritionalValue(0, 0, 100));
            sugar.setId(1L);
            db.add(sugar);

            Ingredient milk = new Ingredient("Milk",
                    new NutritionalValue(3, 3, 5));
            milk.setId(2L);
            db.add(milk);
        }

        @Override
        public ArrayList<Ingredient> getAllIngredientsFromDatabase() {
            return new ArrayList<>(db);
        }

        @Override
        public Ingredient addIngredient(Ingredient ingredient) {
            ingredient.setId(db.size() + 1L);
            db.add(ingredient);
            return ingredient;
        }
    }

    @Override
    public void start(Stage stage) {
        controller = new Add_Del_IngredientCtrl(new FakeServerUtils());
        stage.setScene(new Scene(new StackPane(), 200, 200));
        stage.show();
    }

  /* @Test
    public void testAddIngredientSelectFromListView() {
        AtomicReference<RecipeIngredient> result = new AtomicReference<>();

        Platform.runLater(() -> result.set(controller.addIngredient(null)));
        WaitForAsyncUtils.waitForFxEvents();


        clickOn("Sugar");


        clickOn("#amountField");
        write("50");


        clickOn("OK");
        WaitForAsyncUtils.waitForFxEvents();

        RecipeIngredient ri = result.get();
        assertNotNull(ri);

        assertEquals("Sugar", ri.getIngredientName());
        assertEquals(50.0, ri.getAmount(), 0.0001);
        assertEquals(Unit.Gram, ri.getUnit());
    } */
}

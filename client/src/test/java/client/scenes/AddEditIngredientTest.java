package client.scenes;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.RecipeIngredient;
import commons.Unit;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Skipping GUI tests on CI")
public class AddEditIngredientTest extends ApplicationTest {

    private Add_Del_IngredientCtrl controller;

    @Override
    public void start(Stage stage) {
        controller = new Add_Del_IngredientCtrl();
        stage.setScene(new Scene(new Label("Dummy"), 200, 100));
        stage.show();
    }

    @Test
    void testAddIngredientDialog() {
        FxRobot robot = new FxRobot();
        AtomicReference<RecipeIngredient> result = new AtomicReference<>();

        // Open the dialog and capture result
        Platform.runLater(() -> result.set(controller.addIngredient()));
        WaitForAsyncUtils.waitForFxEvents();

        // Fill in the dialog fields
        robot.clickOn("#nameField").write("Sugar");
        robot.clickOn("#fatField").write("0");
        robot.clickOn("#proteinField").write("0");
        robot.clickOn("#carbsField").write("100");
        robot.clickOn("#amountField").write("50");

        robot.clickOn("OK");
        WaitForAsyncUtils.waitForFxEvents();

        // Validate
        RecipeIngredient ingredient = result.get();
        assertNotNull(ingredient);
        assertEquals("Sugar", ingredient.getIngredientName());
        assertEquals(50, ingredient.getAmount());
        assertEquals(Unit.Gram, ingredient.getUnit());
        assertEquals(0, ingredient.getNutritionalValue().getFat());
        assertEquals(0, ingredient.getNutritionalValue().getProtein());
        assertEquals(100, ingredient.getNutritionalValue().getCarbohydrates());
    }

    @Test
    void testEditIngredientDialog() {
        FxRobot robot = new FxRobot();

        Ingredient original = new Ingredient("Butter", new NutritionalValue(80, 1, 0));
        RecipeIngredient ri = new RecipeIngredient(20, original, Unit.Gram);

        // Open the edit dialog
        Platform.runLater(() -> controller.editIngredient(ri));
        WaitForAsyncUtils.waitForFxEvents();

        // Find text fields
        TextField nameField = robot.lookup(".text-field").nth(0).query();
        TextField fatField = robot.lookup(".text-field").nth(1).query();
        TextField proteinField = robot.lookup(".text-field").nth(2).query();
        TextField carbsField = robot.lookup(".text-field").nth(3).query();
        TextField amountField = robot.lookup(".text-field").nth(4).query();

        // Update fields
        robot.clickOn(nameField).eraseText(nameField.getText().length()).write("Olive Oil");
        robot.clickOn(fatField).eraseText(fatField.getText().length()).write("100");
        robot.clickOn(proteinField).eraseText(proteinField.getText().length()).write("0");
        robot.clickOn(carbsField).eraseText(carbsField.getText().length()).write("0");
        robot.clickOn(amountField).eraseText(amountField.getText().length()).write("10");
        robot.clickOn("OK");
        WaitForAsyncUtils.waitForFxEvents();

        // Assert that the RecipeIngredient object has been updated
        assertEquals("Olive Oil", ri.getIngredientName());
        assertEquals(10, ri.getAmount());
        assertEquals(100, ri.getNutritionalValue().getFat());
        assertEquals(0, ri.getNutritionalValue().getProtein());
        assertEquals(0, ri.getNutritionalValue().getCarbohydrates());
    }

    @Test
    void testAddIngredientCancel() {
        FxRobot robot = new FxRobot();
        AtomicReference<RecipeIngredient> result = new AtomicReference<>();

        Platform.runLater(() -> result.set(controller.addIngredient()));
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("Cancel");
        WaitForAsyncUtils.waitForFxEvents();

        assertNull(result.get(), "Result should be null if dialog cancelled");
    }

    @Test
    void testEditIngredientCancel() {
        FxRobot robot = new FxRobot();

        Ingredient original = new Ingredient("Butter", new NutritionalValue(80, 1, 0));
        RecipeIngredient ri = new RecipeIngredient(20, original, Unit.Gram);

        Platform.runLater(() -> controller.editIngredient(ri));
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("Cancel");
        WaitForAsyncUtils.waitForFxEvents();

        // Ingredient should remain unchanged
        assertEquals("Butter", ri.getIngredientName());
        assertEquals(20, ri.getAmount());
        assertEquals(80, ri.getNutritionalValue().getFat());
        assertEquals(1, ri.getNutritionalValue().getProtein());
        assertEquals(0, ri.getNutritionalValue().getCarbohydrates());
    }
}

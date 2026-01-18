package client.scenes;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.Unit;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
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
        AtomicReference<Ingredient> result = new AtomicReference<>();

        Platform.runLater(() -> {
            result.set(controller.addIngredient());
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#nameField").write("Sugar");
        robot.clickOn("#fatField").write("0");
        robot.clickOn("#proteinField").write("0");
        robot.clickOn("#carbsField").write("100");
        robot.clickOn("#amountField").write("50");


        robot.clickOn("OK");

        WaitForAsyncUtils.waitForFxEvents();

        Ingredient ingredient = result.get();
        assertNotNull(ingredient);
        assertEquals("Sugar", ingredient.getName());
        assertEquals(50, ingredient.getAmount());
        assertEquals(Unit.Gram, ingredient.getUnit());
        assertEquals(0, ingredient.getNutritionalValue().getFat());
        assertEquals(0, ingredient.getNutritionalValue().getProtein());
        assertEquals(100, ingredient.getNutritionalValue().getCarbohydrates());
    }

    @Test
    void testEditIngredientDialog() {
        FxRobot robot = new FxRobot();

        Ingredient ingredient = new Ingredient(
                "Butter",
                new NutritionalValue(80, 1, 0)
        );
        ingredient.setAmount(20);
        ingredient.setUnit(Unit.Gram);

        Platform.runLater(() -> controller.editIngredient(ingredient));
        WaitForAsyncUtils.waitForFxEvents();

        TextField nameField = robot.lookup(".text-field").nth(0).query();
        TextField fatField = robot.lookup(".text-field").nth(1).query();
        TextField proteinField = robot.lookup(".text-field").nth(2).query();
        TextField carbsField = robot.lookup(".text-field").nth(3).query();
        TextField amountField = robot.lookup(".text-field").nth(4).query();

        robot.clickOn(nameField).eraseText(nameField.getText().length()).write("Olive Oil");
        robot.clickOn(fatField).eraseText(fatField.getText().length()).write("100");
        robot.clickOn(proteinField).eraseText(proteinField.getText().length()).write("0");
        robot.clickOn(carbsField).eraseText(carbsField.getText().length()).write("0");
        robot.clickOn(amountField).eraseText(amountField.getText().length()).write("10");
        robot.clickOn("OK");

        assertEquals("Olive Oil", ingredient.getName());
        assertEquals(10, ingredient.getAmount());
        assertEquals(100, ingredient.getNutritionalValue().getFat());
        assertEquals(0, ingredient.getNutritionalValue().getProtein());
        assertEquals(0, ingredient.getNutritionalValue().getCarbohydrates());
    }
}

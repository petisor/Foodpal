package client.scenes;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.Recipe;
import commons.Unit;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class Add_Del_IngredientCtrl {
    public Ingredient addIngredient()
    {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Ingredient");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField();
        TextField fatField= new TextField();
        TextField proteinField = new TextField();
        TextField carbohydratesField = new TextField();
        TextField amountField = new TextField();
        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Fats:"), fatField,
                new Label("Proteins:"),proteinField,
                new Label("Carbohydrates:"),carbohydratesField,
                new Label("Amount:"),amountField,
                new Label("Unit:"),unitChoice
        );
        dialog.getDialogPane().setContent(box);


        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null ;
        double amount;
        double fats;
        double proteins;
        double carbohydrates;

        try
        {
            amount=Double.parseDouble(amountField.getText());
            fats = Double.parseDouble(fatField.getText());
            proteins = Double.parseDouble(proteinField.getText());
            carbohydrates = Double.parseDouble(carbohydratesField.getText());
        }
        catch (NumberFormatException e)
        {
            amount=1;
            fats=1;
            proteins=1;
            carbohydrates=1;
        }
        NutritionalValue nt=new NutritionalValue(fats,proteins,carbohydrates);
        Ingredient ingredient=new Ingredient(nameField.getText(),nt);
        ingredient.setUnit(unitChoice.getValue());
        ingredient.setAmount(amount);
        return ingredient;

    }
}

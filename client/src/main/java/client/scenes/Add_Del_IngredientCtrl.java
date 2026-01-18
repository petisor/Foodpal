package client.scenes;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.RecipeIngredient;
import commons.Unit;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class Add_Del_IngredientCtrl {
    public RecipeIngredient addIngredient()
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
        nameField.setId("nameField");
        fatField.setId("fatField");
        proteinField.setId("proteinField");
        carbohydratesField.setId("carbsField");
        amountField.setId("amountField");
        unitChoice.setId("unitChoice");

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
        RecipeIngredient ri=new RecipeIngredient(amount,ingredient,unitChoice.getValue());
        return ri;

    }
    public boolean editIngredient(RecipeIngredient ingredient) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Ingredient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField(ingredient.getIngredientName());
        TextField fatField = new TextField(String.valueOf(ingredient.getNutritionalValue().getFat()));
        TextField proteinField = new TextField(String.valueOf(ingredient.getNutritionalValue().getProtein()));
        TextField carbohydratesField = new TextField(String.valueOf(ingredient.getNutritionalValue().getCarbohydrates()));
        TextField amountField = new TextField(String.valueOf(ingredient.getAmount()));

        ChoiceBox<Unit> unitChoice =
                new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(ingredient.getUnit());

        VBox box = new VBox(10,
                new Label("Name"), nameField,
                new Label("Fat"), fatField,
                new Label("Protein"), proteinField,
                new Label("Carbohydrates"), carbohydratesField,
                new Label("Amount"), amountField,
                new Label("Unit"), unitChoice
        );
        box.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return false;

        try {
            ingredient.setIngredientName(nameField.getText());
            ingredient.setAmount(Double.parseDouble(amountField.getText()));
            ingredient.setUnit(unitChoice.getValue());

            ingredient.setNutritionalValue(new NutritionalValue(
                    Double.parseDouble(fatField.getText()),
                    Double.parseDouble(proteinField.getText()),
                    Double.parseDouble(carbohydratesField.getText())
            ));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

}

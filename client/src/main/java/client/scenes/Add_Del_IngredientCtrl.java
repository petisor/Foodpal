package client.scenes;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.RecipeIngredient;
import commons.Unit;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.collections.transformation.FilteredList;
import client.utils.ServerUtils;
import com.google.inject.Inject;


import java.util.Optional;

public class Add_Del_IngredientCtrl {
    private final ServerUtils server;

    @Inject
    public Add_Del_IngredientCtrl(ServerUtils server) {
        this.server = server;
    }

    public RecipeIngredient addNewIngredient() {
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
        Ingredient saved = server.addIngredient(new Ingredient(nameField.getText(), nt));

        return new RecipeIngredient(amount, saved, unitChoice.getValue());
    }

    public RecipeIngredient addIngredient() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Ingredient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ObservableList<Ingredient> ingredientsObs =
                FXCollections.observableArrayList(server.getAllIngredientsFromDatabase());


        TextField searchField = new TextField();
        searchField.setPromptText("Search ingredient...");


        ListView<Ingredient> ingredientListView = new ListView<>();
        ingredientListView.setPrefHeight(200);

        ingredientListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Ingredient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });


        FilteredList<Ingredient> filtered = new FilteredList<>(ingredientsObs, x -> true);
        searchField.textProperty().addListener((obs, old, text) -> {
            String q = (text == null) ? "" : text.toLowerCase().trim();
            filtered.setPredicate(ing ->
                    ing != null && ing.getName() != null &&
                            ing.getName().toLowerCase().contains(q)
            );
        });
        ingredientListView.setItems(filtered);


        Button addNewIngredientBtn = new Button("Add new ingredient");
        addNewIngredientBtn.setOnAction(e -> {
            Ingredient saved = createNewIngredientPopup();
            if (saved != null) {
                ingredientsObs.add(saved);
                ingredientListView.getSelectionModel().select(saved);
                ingredientListView.scrollTo(saved);
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        amountField.setId("amountField");

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label("Search:"), searchField,
                new Label("Ingredient list:"), ingredientListView,
                addNewIngredientBtn,
                new Label("Amount:"), amountField,
                new Label("Unit:"), unitChoice
        );

        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null;

        Ingredient selected = ingredientListView.getSelectionModel().getSelectedItem();
        if (selected == null) return null;

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
        } catch (NumberFormatException ex) {
            amount = 1;
        }

        return new RecipeIngredient(amount, selected, unitChoice.getValue());
    }


    private Ingredient createNewIngredientPopup() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New Ingredient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField();
        TextField fatField = new TextField("0");
        TextField proteinField = new TextField("0");
        TextField carbsField = new TextField("0");

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Fats:"), fatField,
                new Label("Proteins:"), proteinField,
                new Label("Carbohydrates:"), carbsField
        );

        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null;

        String name = nameField.getText();
        if (name == null || name.isBlank()) return null;

        double fats, proteins, carbs;
        try {
            fats = Double.parseDouble(fatField.getText());
            proteins = Double.parseDouble(proteinField.getText());
            carbs = Double.parseDouble(carbsField.getText());
        } catch (NumberFormatException e) {
            return null;
        }
        NutritionalValue nv = new NutritionalValue(fats, proteins, carbs);

        Ingredient newIngredient = new Ingredient(name, nv);
        return server.addIngredient(newIngredient);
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

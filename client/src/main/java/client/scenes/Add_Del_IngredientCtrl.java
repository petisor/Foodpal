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
import java.util.ResourceBundle;

public class Add_Del_IngredientCtrl {
    private final ServerUtils server;

    @Inject
    public Add_Del_IngredientCtrl(ServerUtils server) {
        this.server = server;
    }

    public RecipeIngredient addNewIngredient(ResourceBundle bundle) {
        Dialog<ButtonType> dialog = new Dialog<>();
        //default strings just in case bundle is null
        String title="Add ingredient";
        String nameLabel ="Ingredient name";
        String fatLabel="Fats:";
        String proteinLabel="Proteins:";
        String carbLabel="Carbohydrates:";
        String amountLabel ="Amount:";
        String unitLabel="Unit:";
        dialog.setTitle(title);
        String okTxt = (bundle != null && bundle.containsKey("button.ok")) ? bundle.getString("button.ok") : "OK";
        String cancelTxt = (bundle != null && bundle.containsKey("button.cancel")) ? bundle.getString("button.cancel") : "Cancel";

        ButtonType okBtn = new ButtonType(okTxt, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(cancelTxt, ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(okBtn, cancelBtn);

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
                new Label(nameLabel), nameField,
                new Label(fatLabel), fatField,
                new Label(proteinLabel),proteinField,
                new Label(carbLabel),carbohydratesField,
                new Label(amountLabel),amountField,
                new Label(unitLabel),unitChoice
        );
        dialog.getDialogPane().setContent(box);


        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null ;
        String name = nameField.getText();
        if (name == null || name.isBlank()) {
            showAlert("Error", "You must type the ingredient name!");
            return addNewIngredient(bundle); // reopen dialog
        }
        double amount;
        double fats;
        double proteins;
        double carbohydrates;

        try {
            amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Error", "You must type a valid amount!");
            return addNewIngredient(bundle);
        }
        try {
            fats = Double.parseDouble(fatField.getText());
            proteins = Double.parseDouble(proteinField.getText());
            carbohydrates = Double.parseDouble(carbohydratesField.getText());
        } catch (NumberFormatException e) {
            fats = 1;
            proteins = 1;
            carbohydrates = 1;
        }
        NutritionalValue nt=new NutritionalValue(fats,proteins,carbohydrates);
        Ingredient saved = server.addIngredient(new Ingredient(nameField.getText(), nt));

        return new RecipeIngredient(amount, saved, unitChoice.getValue());
    }

    public RecipeIngredient addIngredient(ResourceBundle bundle) {
        Dialog<ButtonType> dialog = new Dialog<>();
        //default strings just in case bundle is null
        String title="Add ingredient";
        String amountLabel ="Amount:";
        String unitLabel="Unit:";
        String searchPrompt="Search ingredient...";
        String searchLabel="Search";
        String ingredientListLabel="Ingredient List";
        String addNewButton="Add new ingredient";
        String amountPrompt="Amount";
        //translate
        if(bundle!=null){
            if(bundle.containsKey("title.add_ingredient"))
                title=bundle.getString("title.add_ingredient");
            if(bundle.containsKey("label.amount"))
                amountLabel =bundle.getString("label.amount");
            if(bundle.containsKey("label.unit"))
                unitLabel= bundle.getString("label.unit");
            if(bundle.containsKey("prompt.search_ingredient"))
                searchPrompt= bundle.getString("prompt.search_ingredient");
            if(bundle.containsKey("label.search"))
                searchLabel= bundle.getString("label.search");
            if(bundle.containsKey("label.ingredient_list"))
                ingredientListLabel= bundle.getString("label.ingredient_list");
            if(bundle.containsKey("button.add_new_ingredient"))
                addNewButton=bundle.getString("button.add_new_ingredient");
            if(bundle.containsKey("prompt.amount")){
                amountPrompt= bundle.getString("prompt.amount");
            }
        }
        dialog.setTitle(title);
        String okTxt = (bundle != null && bundle.containsKey("button.ok")) ? bundle.getString("button.ok") : "OK";
        String cancelTxt = (bundle != null && bundle.containsKey("button.cancel")) ? bundle.getString("button.cancel") : "Cancel";

        ButtonType okBtn = new ButtonType(okTxt, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(cancelTxt, ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(okBtn, cancelBtn);

        ObservableList<Ingredient> ingredientsObs =
                FXCollections.observableArrayList(server.getAllIngredientsFromDatabase());


        TextField searchField = new TextField();
        searchField.setPromptText(searchPrompt);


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


        Button addNewIngredientBtn = new Button(addNewButton);
        addNewIngredientBtn.setOnAction(e -> {
            Ingredient saved = createNewIngredientPopup(bundle);
            if (saved != null) {
                ingredientsObs.add(saved);
                ingredientListView.getSelectionModel().select(saved);
                ingredientListView.scrollTo(saved);
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText(amountPrompt);
        amountField.setId("amountField");

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);

        if (bundle != null) {
            unitChoice.setConverter(new javafx.util.StringConverter<>() {
                @Override
                public String toString(Unit u) {
                    if (u == null) return "";
                    String key = "unit." + u.name().toLowerCase();
                    return bundle.containsKey(key) ? bundle.getString(key) : u.getUnit();
                }

                @Override
                public Unit fromString(String s) {
                    return null;
                }
            });
        }

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label(searchLabel), searchField,
                new Label(ingredientListLabel), ingredientListView,
                addNewIngredientBtn,
                new Label(amountLabel), amountField,
                new Label(unitLabel), unitChoice
        );

        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null;

        Ingredient selected = ingredientListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "You must select an ingredient!");
            return addIngredient(bundle);
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showAlert("Error", "You must type a valid amount!");
            return addIngredient(bundle);
        }

        return new RecipeIngredient(amount, selected, unitChoice.getValue());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    Ingredient createNewIngredientPopup(ResourceBundle bundle) {
        Dialog<ButtonType> dialog = new Dialog<>();
        // default strings just in case bundle is null
        String nameLabel ="Ingredient name";
        String fatLabel="Fats:";
        String proteinLabel="Proteins:";
        String carbLabel="Carbohydrates:";
        String newIngredientTitle="Create new Ingredient";

        // translate
        if(bundle!=null){
            if(bundle.containsKey("label.ingredients_name"))
                nameLabel= bundle.getString("label.ingredients_name");
            if(bundle.containsKey("label.fat"))
                fatLabel= bundle.getString("label.fat");
            if(bundle.containsKey("label.protein"))
                proteinLabel= bundle.getString("label.protein");
            if(bundle.containsKey("label.carbs"))
                carbLabel= bundle.getString("label.carbs");
            if(bundle.containsKey("title.new_ingredient"))
                newIngredientTitle= bundle.getString("title.new_ingredient");
        }

        dialog.setTitle(newIngredientTitle);
        String okTxt = (bundle != null && bundle.containsKey("button.ok")) ? bundle.getString("button.ok") : "OK";
        String cancelTxt = (bundle != null && bundle.containsKey("button.cancel")) ? bundle.getString("button.cancel") : "Cancel";

        ButtonType okBtn = new ButtonType(okTxt, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(cancelTxt, ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(okBtn, cancelBtn);

        TextField nameField = new TextField();
        TextField fatField = new TextField();
        TextField proteinField = new TextField();
        TextField carbsField = new TextField();

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label(nameLabel), nameField,
                new Label(fatLabel), fatField,
                new Label(proteinLabel), proteinField,
                new Label(carbLabel), carbsField
        );

        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return null;

        String name = nameField.getText();
        if (name == null || name.isBlank()) {
            showAlert("Error", "You must type the ingredient name!");
            return createNewIngredientPopup(bundle); // reopen dialog
        }

        double fats, proteins, carbs;
        try {
            fats = Double.parseDouble(fatField.getText());
        } catch (NumberFormatException e) {
            showAlert("Error", "You must type a valid fat value!");
            return createNewIngredientPopup(bundle);
        }

        try {
            proteins = Double.parseDouble(proteinField.getText());
        } catch (NumberFormatException e) {
            showAlert("Error", "You must type a valid protein value!");
            return createNewIngredientPopup(bundle);
        }

        try {
            carbs = Double.parseDouble(carbsField.getText());
        } catch (NumberFormatException e) {
            showAlert("Error", "You must type a valid carbohydrates value!");
            return createNewIngredientPopup(bundle);
        }

        NutritionalValue nv = new NutritionalValue(fats, proteins, carbs);
        Ingredient newIngredient = new Ingredient(name, nv);

        return server.addIngredient(newIngredient);
    }



    public boolean editIngredient(RecipeIngredient ingredient, ResourceBundle bundle) {

        Dialog<ButtonType> dialog = new Dialog<>();
        String title="Edit Ingredient";
        String nameLabel ="Name";
        String fatLabel="Fats:";
        String proteinLabel="Proteins:";
        String carbLabel="Carbohydrates:";
        String amountLabel ="Amount:";
        String unitLabel="Unit:";
        //translate
        if(bundle!=null){
            if(bundle.containsKey("title.edit_ingredient"))
                title=bundle.getString("title.edit_ingredient");
            if(bundle.containsKey("label.ingredients_name"))
                nameLabel= bundle.getString("label.ingredients_name");
            if(bundle.containsKey("label.fat"))
                fatLabel=bundle.getString("label.fat");
            if(bundle.containsKey("label.protein"))
                proteinLabel=bundle.getString("label.protein");
            if(bundle.containsKey("label.carbs"))
                carbLabel=bundle.getString("label.carbs");
            if(bundle.containsKey("label.amount"))
                amountLabel =bundle.getString("label.amount");
            if(bundle.containsKey("label.unit"))
                unitLabel= bundle.getString("label.unit");
        }
        dialog.setTitle(title);
        String okTxt = (bundle != null && bundle.containsKey("button.ok")) ? bundle.getString("button.ok") : "OK";
        String cancelTxt = (bundle != null && bundle.containsKey("button.cancel")) ? bundle.getString("button.cancel") : "Cancel";

        ButtonType okBtn = new ButtonType(okTxt, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(cancelTxt, ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(okBtn, cancelBtn);

        TextField nameField = new TextField(ingredient.getIngredientName());
        TextField fatField = new TextField(String.valueOf(ingredient.getNutritionalValue().getFat()));
        TextField proteinField = new TextField(String.valueOf(ingredient.getNutritionalValue().getProtein()));
        TextField carbohydratesField = new TextField(String.valueOf(ingredient.getNutritionalValue().getCarbohydrates()));
        TextField amountField = new TextField(String.valueOf(ingredient.getAmount()));

        ChoiceBox<Unit> unitChoice =
                new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(ingredient.getUnit());

        VBox box = new VBox(10,
                new Label(nameLabel), nameField,
                new Label(fatLabel), fatField,
                new Label(proteinLabel), proteinField,
                new Label(carbLabel), carbohydratesField,
                new Label(amountLabel), amountField,
                new Label(unitLabel), unitChoice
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

    public Ingredient editExistingIngredientPopup(Ingredient ingredient, ResourceBundle bundle) {
        Dialog<ButtonType> dialog = new Dialog<>();
        String title = "Edit Ingredient";
        String nameLabel ="Ingredient name";
        String fatLabel="Fats:";
        String proteinLabel="Proteins:";
        String carbLabel="Carbohydrates:";

        // translations
        if(bundle != null){
            if(bundle.containsKey("title.edit_ingredient")) title = bundle.getString("title.edit_ingredient");
            if(bundle.containsKey("label.ingredients_name")) nameLabel = bundle.getString("label.ingredients_name");
            if(bundle.containsKey("label.fat")) fatLabel = bundle.getString("label.fat");
            if(bundle.containsKey("label.protein")) proteinLabel = bundle.getString("label.protein");
            if(bundle.containsKey("label.carbs")) carbLabel = bundle.getString("label.carbs");
        }

        dialog.setTitle(title);
        String okTxt = (bundle != null && bundle.containsKey("button.ok")) ? bundle.getString("button.ok") : "OK";
        String cancelTxt = (bundle != null && bundle.containsKey("button.cancel")) ? bundle.getString("button.cancel") : "Cancel";

        ButtonType okBtn = new ButtonType(okTxt, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(cancelTxt, ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(okBtn, cancelBtn);

        TextField nameField = new TextField(ingredient.getName());
        TextField fatField = new TextField(String.valueOf(ingredient.getNutritionalValue().getFat()));
        TextField proteinField = new TextField(String.valueOf(ingredient.getNutritionalValue().getProtein()));
        TextField carbsField = new TextField(String.valueOf(ingredient.getNutritionalValue().getCarbohydrates()));

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label(nameLabel), nameField,
                new Label(fatLabel), fatField,
                new Label(proteinLabel), proteinField,
                new Label(carbLabel), carbsField
        );
        dialog.getDialogPane().setContent(box);

        Optional<ButtonType> result = dialog.showAndWait();
        if(result.isEmpty() || result.get() != ButtonType.OK) return null;

        if(nameField.getText() == null || nameField.getText().isBlank()){
            showAlert("Error", "Ingredient name cannot be empty!");
            return editExistingIngredientPopup(ingredient, bundle);
        }

        double fats, proteins, carbs;
        try {
            fats = Double.parseDouble(fatField.getText());
            proteins = Double.parseDouble(proteinField.getText());
            carbs = Double.parseDouble(carbsField.getText());
        } catch(NumberFormatException e){
            showAlert("Error", "Please enter valid numeric values!");
            return editExistingIngredientPopup(ingredient, bundle);
        }
        ingredient.setName(nameField.getText().trim());
        ingredient.setNutritionalValue(new NutritionalValue(fats, proteins, carbs));

        return server.updateIngredient(ingredient.getId(), ingredient);
    }


}

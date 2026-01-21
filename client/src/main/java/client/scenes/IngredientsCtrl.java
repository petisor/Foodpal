package client.scenes;

import client.Main;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.NutritionalValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.input.KeyCode;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;


import java.net.URL;
import java.util.*;

public class IngredientsCtrl implements Initializable {

    private PrimaryCtrl primaryCtrl;
    private final ServerUtils server;
    private ResourceBundle resourceBundle;

    @FXML
    ListView<Ingredient> ingredientListView;

    @FXML
    TextField searchField;

    @FXML
    private Label nameLabel;

    @FXML
    private Label proteinLabel;
    @FXML
    private Label fatLabel;
    @FXML
    private Label carbsLabel;

    @FXML
    private Label kcalTextLabel;

    @FXML
    private Label kcalLabel;

    @FXML
    private Label usedInRecipesLabel;

    @FXML
    private Button editButton;

    @FXML
    private VBox detailsVBox;
    @FXML
    private Label placeholderLabel;

    @FXML
    private Button optionsButton;
    @FXML
    private Button applyButton;
    @FXML
    private TextField nameField;
    @FXML
    private TextField proteinField;
    @FXML
    private TextField fatField;
    @FXML
    private TextField carbsField;

    private boolean editing = false;

    private Ingredient selectedIngredient;

    ObservableList<Ingredient> ingredientObservableList;

    @Inject
    public IngredientsCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {
        this.resourceBundle=resourceBundle;
        ingredientObservableList = ingredientListView.getItems();
        ingredientObservableList.clear();
        clickRefresh();

        clearDetails();

        searchField.setOnAction(event -> searchIngredient());
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                searchField.clear();
                clickRefresh();
                ingredientListView.requestFocus();
                e.consume();
            }
        });

        ingredientListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected == null) {
                        clearDetails();
                    } else {
                        selectedIngredient = selected;
                        showIngredientDetails(selected);
                    }
                }
        );

        ingredientListView.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Ingredient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
    }
    private void showIngredientDetails(Ingredient ingredient) {
        placeholderLabel.setVisible(false);
        detailsVBox.setVisible(true);

        nameLabel.setText(ingredient.getName());

        NutritionalValue nv = ingredient.getNutritionalValue();
        if (nv != null) {
            proteinLabel.setText(String.valueOf(nv.getProtein()));
            fatLabel.setText(String.valueOf(nv.getFat()));
            carbsLabel.setText(String.valueOf(nv.getCarbohydrates()));

            kcalLabel.setText(String.valueOf(nv.getKcal()));
        } else {
            proteinLabel.setText("0");
            fatLabel.setText("0");
            carbsLabel.setText("0");

            kcalLabel.setText("0");
        }

        proteinLabel.setVisible(true);
        fatLabel.setVisible(true);
        carbsLabel.setVisible(true);

        int recipeCount = getRecipeUsageCount(ingredient);
        String notUsed = "Not yet used in any recipe";
        String usedIn = "Used in %d recipe(s)";

        if (resourceBundle != null) {
            if (resourceBundle.containsKey("label.not_used_recipe"))
                notUsed = resourceBundle.getString("label.not_used_recipe");
            if (resourceBundle.containsKey("label.used_in_recipes"))
                usedIn = resourceBundle.getString("label.used_in_recipes");
        }
        usedInRecipesLabel.setText(
                ingredient.getId() == null
                        ? notUsed
                        : String.format(usedIn, recipeCount)
        );
    }

    @FXML
    private void clickEditIngredient() {
        if (selectedIngredient == null) return;

        Add_Del_IngredientCtrl ctrl = Main.INJECTOR.getInstance(Add_Del_IngredientCtrl.class);

        Ingredient updated = editIngredientPopup(selectedIngredient, resourceBundle);
        if (updated != null) {
            clickRefresh();
            ingredientObservableList.stream()
                    .filter(i -> i.getId().equals(updated.getId()))
                    .findFirst()
                    .ifPresent(i -> {
                        ingredientListView.getSelectionModel().select(i);
                        ingredientListView.scrollTo(i);
                        showIngredientDetails(i);
                    });
        }
    }

    public Ingredient editIngredientPopup(Ingredient ingredient, ResourceBundle bundle) {
        Dialog<ButtonType> dialog = new Dialog<>();
        String title = "Edit Ingredient";
        String nameLabel = "Ingredient name";
        String fatLabel = "Fats:";
        String proteinLabel = "Proteins:";
        String carbLabel = "Carbohydrates:";

        if (bundle != null) {
            if (bundle.containsKey("title.edit_ingredient")) title = bundle.getString("title.edit_ingredient");
            if (bundle.containsKey("label.ingredients_name")) nameLabel = bundle.getString("label.ingredients_name");
            if (bundle.containsKey("label.fat")) fatLabel = bundle.getString("label.fat");
            if (bundle.containsKey("label.protein")) proteinLabel = bundle.getString("label.protein");
            if (bundle.containsKey("label.carbs")) carbLabel = bundle.getString("label.carbs");
        }

        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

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
        if (result.isEmpty() || result.get() != ButtonType.OK) return null;

        if (nameField.getText() == null || nameField.getText().isBlank()) {
            showAlert("Error", "Ingredient name cannot be empty!");
            return editIngredientPopup(ingredient, bundle);
        }

        double fats, proteins, carbs;
        try {
            fats = Double.parseDouble(fatField.getText());
            proteins = Double.parseDouble(proteinField.getText());
            carbs = Double.parseDouble(carbsField.getText());
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numeric values for fats, proteins, and carbs!");
            return editIngredientPopup(ingredient, bundle);
        }

        // Update ingredient and save
        ingredient.setName(nameField.getText().trim());
        ingredient.setNutritionalValue(new NutritionalValue(fats, proteins, carbs));

        return server.updateIngredient(ingredient.getId(), ingredient);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void clickBack() {
        clearDetails();
        primaryCtrl.showWelcome();
    }

    @FXML
    void clickRefresh() {
        try {
            ArrayList<Ingredient> ingredients = server.getAllIngredientsFromDatabase();
            ingredientObservableList.clear();

            ingredients.sort(Comparator.comparing(Ingredient::getName));

            ingredientObservableList.addAll(ingredients);
        } catch (Exception e) {
            ingredientObservableList.clear();
            e.printStackTrace();
        }
    }


    @FXML
    void searchIngredient() {
        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            clickRefresh();
            return;
        }
        try {
            var client = ClientBuilder.newClient();
            var target = client.target("http://localhost:8080/api/search/ingredients")
                    .queryParam("q", query);
            List<Ingredient> found = target
                    .request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Ingredient>>() {});

            ingredientObservableList.clear();
            ingredientObservableList.addAll(found);
            ingredientListView.requestFocus();
        } catch (Exception e) {
            ingredientObservableList.clear();
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddIngredient() {
        Add_Del_IngredientCtrl ctrl = Main.INJECTOR.getInstance(Add_Del_IngredientCtrl.class);

        Ingredient addedIngredient = ctrl.createNewIngredientPopup(resourceBundle);
        if (addedIngredient != null) {
            clickRefresh();
            ingredientObservableList.stream()
                    .filter(i -> i.getId().equals(addedIngredient.getId()))
                    .findFirst()
                    .ifPresent(i -> {
                        ingredientListView.getSelectionModel().select(i);
                        ingredientListView.scrollTo(i);
                        showIngredientDetails(i);
                    });
        }
    }

    private int getRecipeUsageCount(Ingredient ingredient) {
        if (ingredient == null || ingredient.getId() == null) {
            return 0;
        }
        return server.countRecipesUsingIngredient(ingredient.getId());
    }


    @FXML
    private void clickDeleteIngredient() {
        Ingredient selected = ingredientListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int recipeCount = getRecipeUsageCount(selected);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        String title = "Delete Ingredient";
        String header = "Do you want to delete this ingredient?";
        String content = "It is used in %d recipe(s).";
        String btnOk = "Yes";
        String btnCancel = "Cancel";

        if (resourceBundle != null) {
            if (resourceBundle.containsKey("title.delete_ingredient")) title = resourceBundle.getString("title.delete_ingredient");
            if (resourceBundle.containsKey("header.delete_ingredient")) header = resourceBundle.getString("header.delete_ingredient");
            if (resourceBundle.containsKey("content.delete_ingredient_usage")) content = resourceBundle.getString("content.delete_ingredient_usage");
            if (resourceBundle.containsKey("button.yes")) btnOk = resourceBundle.getString("button.yes"); // Reuse yes/no or ok/cancel
            if (resourceBundle.containsKey("button.cancel")) btnCancel = resourceBundle.getString("button.cancel");
        }
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(String.format(content, recipeCount));

        ButtonType okBtn = new ButtonType(btnOk, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType(btnCancel, ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(okBtn, cancelBtn);

        alert.showAndWait().ifPresent(response -> {
            if (response == okBtn) {
                deleteIngredient(selected);
            }
        });
    }


    private void deleteIngredient(Ingredient ingredient) {
        server.deleteIngredient(ingredient.getId());
        ingredientObservableList.remove(ingredient);

        nameLabel.setText("");
        kcalLabel.setText("0");
        usedInRecipesLabel.setText("");
    }

    private void clearDetails() {
        selectedIngredient = null;

        placeholderLabel.setVisible(true);
        detailsVBox.setVisible(false);

        nameLabel.setText("Choose an ingredient or add a new one");

        kcalLabel.setText("");
        usedInRecipesLabel.setText("");

        exitEditMode();
    }


    @FXML
    private void startEdit() {
        if (selectedIngredient == null) return;

        editing = true;
        applyButton.setVisible(true);

        // Hide static labels, show editable fields
        nameLabel.setVisible(false);
        nameField.setVisible(true);
        nameField.setText(selectedIngredient.getName());

        proteinLabel.setVisible(false);
        fatLabel.setVisible(false);
        carbsLabel.setVisible(false);

        proteinField.setVisible(true);
        fatField.setVisible(true);
        carbsField.setVisible(true);

        proteinField.setEditable(true);
        fatField.setEditable(true);
        carbsField.setEditable(true);

        // **Hide extra labels and edit button**
        kcalLabel.setVisible(false);
        kcalTextLabel.setVisible(false);

        editButton.setVisible(false);
        kcalTextLabel.setVisible(false);
        kcalLabel.setVisible(false);
        usedInRecipesLabel.setVisible(false);
    }


    @FXML
    private void applyEdit() {
        if (selectedIngredient == null) return;

        try {
            // Parse nutritional values
            NutritionalValue nv = new NutritionalValue(
                    Double.parseDouble(fatField.getText().trim()),
                    Double.parseDouble(proteinField.getText().trim()),
                    Double.parseDouble(carbsField.getText().trim())
            );

            selectedIngredient.setName(nameField.getText().trim());
            selectedIngredient.setNutritionalValue(nv);

            Ingredient updated;

            if (selectedIngredient.getId() == null) {
                updated = server.addIngredient(selectedIngredient);
                ingredientObservableList.add(updated);
                int index = ingredientObservableList.indexOf(selectedIngredient);

            } else {
                updated = server.updateIngredient(selectedIngredient.getId(), selectedIngredient);

                int index = ingredientObservableList.indexOf(selectedIngredient);
                if (index >= 0) {
                    ingredientObservableList.set(index, updated);
                }
            }

            nameLabel.setVisible(true);
            nameField.setVisible(false);

            proteinLabel.setVisible(true);
            fatLabel.setVisible(true);
            carbsLabel.setVisible(true);

            proteinField.setVisible(false);
            fatField.setVisible(false);
            carbsField.setVisible(false);

            showIngredientDetails(updated);

            selectedIngredient = updated;

            editing = false;
            applyButton.setVisible(false);

        } catch (Exception e) {
            e.printStackTrace();
            String errorTitle="Error";
            String errorMsg="Failed to save ingredient";
            if(resourceBundle != null) {
                if(resourceBundle.containsKey("title.error")) errorTitle = resourceBundle.getString("title.error");
                if(resourceBundle.containsKey("alert.save_ingredient_fail")) errorMsg = resourceBundle.getString("alert.save_ingredient_fail");
            }
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(errorTitle);
            alert.setHeaderText(null);
            alert.setContentText(errorMsg+e.getMessage());
            alert.showAndWait();
        }

        editButton.setVisible(true);
        kcalTextLabel.setVisible(true);
        kcalLabel.setVisible(true);
        usedInRecipesLabel.setVisible(true);

    }

    private void exitEditMode() {
        editing = false;
        applyButton.setVisible(false);

        // show labels again
        nameLabel.setVisible(true);
        proteinLabel.setVisible(true);
        fatLabel.setVisible(true);
        carbsLabel.setVisible(true);

        // Hide edit fields
        nameField.setVisible(false);
        proteinField.setVisible(false);
        fatField.setVisible(false);
        carbsField.setVisible(false);

        // Make sure edit button and labels come back
        editButton.setVisible(true);
        kcalTextLabel.setVisible(true);
        kcalLabel.setVisible(true);
        usedInRecipesLabel.setVisible(true);

        proteinField.setEditable(true);
        fatField.setEditable(true);
        carbsField.setEditable(true);
    }

    @FXML
    private void openOptions() {

        MenuItem deleteAllItem = new MenuItem("Delete all ingredients");
        deleteAllItem.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");

        deleteAllItem.setOnAction(e -> {
            showDeleteAllConfirmation();
        });

        ContextMenu menu = new ContextMenu(deleteAllItem);

        menu.show(optionsButton,
                Side.BOTTOM,
                0,
                0);
    }

    private void deleteAllIngredients() {
        server.deleteAllIngredients();

        clickRefresh();
        clearDetails();
    }


    private void showDeleteAllConfirmation() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete all ingredients");
        alert.setHeaderText("Are you sure?");
        alert.setContentText(
                "This will delete ALL ingredients.\n" +
                        "They will also be removed from ALL recipes.\n\n" +
                        "This action cannot be undone."
        );

        ButtonType deleteBtn = new ButtonType("Delete all", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(deleteBtn, cancelBtn);

        alert.showAndWait().ifPresent(result -> {
            if (result == deleteBtn) {
                deleteAllIngredients();
            }
        });
    }

    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl){
        this.primaryCtrl=primaryCtrl;
    }

}

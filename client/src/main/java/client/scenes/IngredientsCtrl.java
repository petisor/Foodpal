package client.scenes;

import client.Main;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.NutritionalValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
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
    private TextField proteinField;

    @FXML
    private TextField fatField;

    @FXML
    private TextField carbsField;

    @FXML
    private Label kcalTextLabel;

    @FXML
    private Label kcalLabel;

    @FXML
    private Label usedInRecipesLabel;

    @FXML
    private Button applyButton;

    @FXML
    private Button editButton;

    @FXML
    private TextField nameField;

    @FXML
    private VBox detailsVBox;
    @FXML
    private Label placeholderLabel;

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
                    if (editing) {
                        ingredientListView.getSelectionModel().select(old);
                        return;
                    }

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

            proteinField.setText(String.valueOf(nv.getProtein()));
            fatField.setText(String.valueOf(nv.getFat()));
            carbsField.setText(String.valueOf(nv.getCarbohydrates()));

            kcalLabel.setText(String.valueOf(nv.getKcal()));
        } else {
            proteinLabel.setText("0");
            fatLabel.setText("0");
            carbsLabel.setText("0");

            proteinField.clear();
            fatField.clear();
            carbsField.clear();

            kcalLabel.setText("0");
        }

        proteinLabel.setVisible(true);
        fatLabel.setVisible(true);
        carbsLabel.setVisible(true);

        proteinField.setVisible(false);
        fatField.setVisible(false);
        carbsField.setVisible(false);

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
    private void clickBack() {
        exitEditMode();
        clearDetails();
        primaryCtrl.showWelcome();
    }

    @FXML
    void clickRefresh() {
        try {
            ArrayList<Ingredient> ingredients = server.getAllIngredientsFromDatabase();
            ingredientObservableList.clear();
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AddNewIngredient.fxml"));
            loader.setResources(this.resourceBundle);
            loader.setControllerFactory(Main.INJECTOR::getInstance);

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Add Ingredient");

            AddNewIngredientCtrl ctrl = loader.getController();
            ctrl.setObservableList(ingredientObservableList);

            stage.showAndWait();

            Ingredient added = ctrl.getAddedIngredient();
            if (added != null) {
                ingredientListView.getSelectionModel().select(added);
                ingredientListView.scrollTo(added);
                showIngredientDetails(added);
            }

        } catch (Exception e) {
            e.printStackTrace();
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
        proteinField.clear();
        fatField.clear();
        carbsField.clear();
        kcalLabel.setText("0");
        usedInRecipesLabel.setText("");
    }

    private void clearDetails() {
        selectedIngredient = null;

        placeholderLabel.setVisible(true);
        detailsVBox.setVisible(false);

        nameLabel.setText("Choose an ingredient or add a new one");

        nameField.clear();
        proteinField.clear();
        fatField.clear();
        carbsField.clear();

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
        System.out.println("Options button clicked");
    }

    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl){
        this.primaryCtrl=primaryCtrl;
    }

}

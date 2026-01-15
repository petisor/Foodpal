package client.scenes;

import client.Main;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.NutritionalValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;

public class IngredientsCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    ListView<Ingredient> ingredientListView;

    @FXML
    TextField searchField;

    @FXML
    private Label nameLabel;

    @FXML
    private TextField proteinField;

    @FXML
    private TextField fatField;

    @FXML
    private TextField carbsField;

    @FXML
    private Label kcalLabel;

    @FXML
    private Label usedInRecipesLabel;

    private ObservableList<Ingredient> ingredientObservableList;

    @Inject
    public IngredientsCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    private void initialize() {
        ingredientObservableList = ingredientListView.getItems();
        ingredientObservableList.clear();
        clickRefresh();

        ingredientListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        showIngredientDetails(newVal);
                    }
                });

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
        nameLabel.setText(ingredient.getName());

        NutritionalValue nv = ingredient.getNutritionalValue();
        if (nv != null) {
            proteinField.setText(String.valueOf(nv.getProtein()));
            fatField.setText(String.valueOf(nv.getFat()));
            carbsField.setText(String.valueOf(nv.getCarbohydrates()));
            kcalLabel.setText(String.valueOf(nv.getKcal()));
        } else {
            proteinField.clear();
            fatField.clear();
            carbsField.clear();
            kcalLabel.setText("0");
        }

        int recipeCount = ingredient.getRecipes() != null ? ingredient.getRecipes().size() : 0;
        usedInRecipesLabel.setText("Used in " + recipeCount + " recipe(s)");
    }


    @FXML
    private void clickBack() {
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
        String query = searchField.getText().trim().toLowerCase();
        try {
            ArrayList<Ingredient> ingredients = server.getAllIngredientsFromDatabase();
            ingredientObservableList.clear();
            for (Ingredient ing : ingredients) {
                if (ing.getName().toLowerCase().contains(query)) {
                    ingredientObservableList.add(ing);
                }
            }
        } catch (Exception e) {
            ingredientObservableList.clear();
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddIngredient() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AddNewIngredient.fxml"));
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


    @FXML
    private void clickDeleteIngredient() {
        Ingredient selected = ingredientListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int recipeCount = selected.getRecipes() != null ? selected.getRecipes().size() : 0;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Ingredient");
        alert.setHeaderText("Do you want to delete this ingredient?");
        alert.setContentText("It is used in " + recipeCount + " recipe(s).");

        ButtonType okBtn = new ButtonType("OK");
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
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


    @FXML
    private void openOptions() {
        System.out.println("Options button clicked");
    }
}

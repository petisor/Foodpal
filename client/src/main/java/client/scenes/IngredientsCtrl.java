package client.scenes;

import client.Main;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.NutritionalValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;

public class IngredientsCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<Ingredient> ingredientListView;

    @FXML
    private TextField searchField;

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

    @Inject
    public IngredientsCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    private void initialize() {
        ingredientListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Ingredient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        ingredientListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        showIngredientDetails(newVal);
                    }
                });

        clickRefresh();
    }

    private void showIngredientDetails(Ingredient ingredient) {
        nameLabel.setText(ingredient.getName());

        NutritionalValue nv = ingredient.getNutritionalValue();
        if (nv != null) {
            proteinField.setText(String.valueOf(nv.getProtein()));
            fatField.setText(String.valueOf(nv.getFat()));
            carbsField.setText(String.valueOf(nv.getCarbohydrates()));
            kcalLabel.setText(String.valueOf(ingredient.getKcal()));
        } else {
            proteinField.clear();
            fatField.clear();
            carbsField.clear();
            kcalLabel.setText("0");
        }

        if (ingredient.getRecipe() != null) {
            usedInRecipesLabel.setText("Used in 1 recipe");
        } else {
            usedInRecipesLabel.setText("Not used in any recipes");
        }
    }

    @FXML
    private void clickBack() {
        primaryCtrl.showWelcome();
    }

    @FXML
    private void clickRefresh() {
        try {
            ArrayList<Ingredient> ingredients =
                    server.getAllIngredientsFromDatabase();
            ingredientListView.getItems().setAll(ingredients);
        } catch (Exception e) {
            ingredientListView.getItems().clear();
            e.printStackTrace();
        }
    }

    @FXML
    private void searchIngredient() {
        String query = searchField.getText().trim().toLowerCase();
        try {
            ArrayList<Ingredient> ingredients =
                    server.getAllIngredientsFromDatabase();

            ingredientListView.getItems().clear();
            for (Ingredient ing : ingredients) {
                if (ing.getName().toLowerCase().contains(query)) {
                    ingredientListView.getItems().add(ing);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddIngredient() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/client/scenes/AddNewIngredient.fxml")
            );
            loader.setControllerFactory(Main.INJECTOR::getInstance);

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Add Ingredient");

            stage.showAndWait();

            clickRefresh();

            if (!ingredientListView.getItems().isEmpty()) {
                Ingredient last =
                        ingredientListView.getItems()
                                .get(ingredientListView.getItems().size() - 1);

                ingredientListView.getSelectionModel().select(last);
                ingredientListView.scrollTo(last);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void clickDeleteIngredient() {
        Ingredient selected =
                ingredientListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Delete Ingredient: " + selected.getName());
        }
    }

    @FXML
    private void openOptions() {
        System.out.println("Options button clicked");
    }
}

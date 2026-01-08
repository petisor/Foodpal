package client.scenes;

import client.Main;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.NutritionalValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.util.ArrayList;

public class IngredientsCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    ListView<String> ingredientListView;

    @FXML
    TextField searchField;

    private ObservableList<String> ingredientObservableList;

    @Inject
    public IngredientsCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    private void initialize() {
        ingredientObservableList = ingredientListView.getItems(); // link to ListView
        ingredientObservableList.clear();
        clickRefresh();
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
            for (Ingredient ing : ingredients) {
                ingredientObservableList.add(ing.getName());
            }
        } catch (Exception e) {
            ingredientObservableList.clear();
            ingredientObservableList.add("Error loading ingredients");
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
                    ingredientObservableList.add(ing.getName());
                }
            }
        } catch (Exception e) {
            ingredientObservableList.clear();
            ingredientObservableList.add("Error searching ingredients");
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

            AddNewIngredientCtrl ctrl = loader.getController();
            ctrl.setObservableList(ingredientObservableList); // Pass the list for automatic update

            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickDeleteIngredient() {
        String selected = ingredientListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Delete Ingredient: " + selected);
        }
    }

    @FXML
    private void openOptions() {
        System.out.println("Options button clicked");
    }
}

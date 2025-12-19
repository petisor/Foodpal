package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;

public class IngredientsCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<String> ingredientListView;

    @FXML
    private TextField searchField;

    @Inject
    public IngredientsCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    private void initialize() {
        ingredientListView.getItems().clear();
        clickRefresh();
    }

    @FXML
    private void clickBack() {
        primaryCtrl.showWelcome();
    }

    @FXML
    private void clickRefresh() {
        try {
            ArrayList<Ingredient> ingredients = server.getAllIngredientsFromDatabase();
            ingredientListView.getItems().clear();
            for (Ingredient ing : ingredients) {
                ingredientListView.getItems().add(ing.getName());
            }
        } catch (Exception e) {
            ingredientListView.getItems().clear();
            ingredientListView.getItems().add("Error loading ingredients");
            e.printStackTrace();
        }
    }

    @FXML
    private void searchIngredient() {
        String query = searchField.getText().trim().toLowerCase();
        try {
            ArrayList<Ingredient> ingredients = server.getAllIngredientsFromDatabase();
            ingredientListView.getItems().clear();
            for (Ingredient ing : ingredients) {
                if (ing.getName().toLowerCase().contains(query)) {
                    ingredientListView.getItems().add(ing.getName());
                }
            }
        } catch (Exception e) {
            ingredientListView.getItems().clear();
            ingredientListView.getItems().add("Error searching ingredients");
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddIngredient() {
        System.out.println("Add Ingredient clicked");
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

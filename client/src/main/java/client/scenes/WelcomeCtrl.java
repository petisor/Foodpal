package client.scenes;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class WelcomeCtrl implements Initializable {

    @FXML
    private ListView<RecipeData> recipeListView;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        // Add hardcoded recipes
        List<RecipeData> recipes = List.of(
                new RecipeData("Recipe 1", 500, 30),
                new RecipeData("Recipe 2", 400, 25),
                new RecipeData("Recipe 3", 300, 15),
                new RecipeData("Recipe 4", 350, 20),
                new RecipeData("Recipe 5", 600, 45)
        );
        recipeListView.getItems().addAll(recipes);

        // Now each cell is an independent, clickable recipe
        recipeListView.setCellFactory(list -> new ListCell<>() {

            private Parent root;
            private RecipeListItemCtrl controller;

            {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("RecipeListItem.fxml"));
                    root = loader.load();
                    controller = loader.getController();

                    root.setOnMouseClicked(e -> {
                        if (getItem() != null)
                            openDBRecipe(getItem().name);
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void updateItem(RecipeData recipe, boolean empty) {
                super.updateItem(recipe, empty);

                if (empty || recipe == null) {
                    setGraphic(null);
                } else {
                    controller.nameLabel.setText(recipe.name);
                    controller.kcalLabel.setText(recipe.kcal + " kcal");
                    controller.timeLabel.setText(recipe.time + " min");
                    setGraphic(root);
                }
            }
        });
    }

    private void openDBRecipe(String recipeName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/DBRecipes.fxml"));
            Parent root = loader.load();


            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class RecipeData {
        String name;
        int kcal;
        int time;

        RecipeData(String name, int kcal, int time) {
            this.name = name;
            this.kcal = kcal;
            this.time = time;
        }
    }

    @FXML
    private void clickMyRecipes() {
        System.out.println("My recipes button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/myRecipes.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("My Recipes");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickShoppingList() {
        System.out.println("Shopping list button clicked!");
    }
}

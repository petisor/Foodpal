//Anastasiia
package client.scenes;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class WelcomeCtrl implements Initializable {
    @FXML
    private VBox recipeListVBox;
    @FXML
    public void initialize(URL location, ResourceBundle resources) {
        // Hardcoded recipes. TODO: change later!!!!!!
        List<RecipeData> recipes = new ArrayList<>();
        recipes.add(new RecipeData("Recipe 1", 500, 30));
        recipes.add(new RecipeData("Recipe 2", 400, 25));
        recipes.add(new RecipeData("Recipe 3", 300, 15));
        recipes.add(new RecipeData("Recipe 4", 350, 20));
        recipes.add(new RecipeData("Recipe 5", 600, 45));
        recipes.add(new RecipeData("Recipe 6", 250, 15));
        recipes.add(new RecipeData("Recipe 7", 450, 30));
        recipes.add(new RecipeData("Recipe 8", 200, 10));
        recipes.add(new RecipeData("Recipe 9", 400, 20));
        recipes.add(new RecipeData("Recipe 10", 500, 50));

        for (RecipeData recipe : recipes) {
            VBox recipeBox = new VBox();
            recipeBox.setSpacing(5);
            //recipeBox.setStyle("-fx-padding: 10; -fx-border-color: #cccccc; -fx-border-width: 1; -fx-background-color: #f9f9f9;");

            Label nameLabel = new Label(recipe.name);
            //nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            HBox infoBox = new HBox();
            infoBox.setSpacing(10);
            Label kcalLabel = new Label(recipe.kcal + " kcal");
            Label timeLabel = new Label(recipe.time + " min");
            infoBox.getChildren().addAll(kcalLabel, timeLabel);
            recipeBox.getChildren().addAll(nameLabel, infoBox);

            recipeBox.setOnMouseClicked(e -> openRecipeWindow(recipe.name));
            recipeBox.setCursor(Cursor.HAND);

            recipeListVBox.getChildren().add(recipeBox);
        }
    }

    private void openRecipeWindow(String recipeName) {
        // TODO: open recipe window
        System.out.println("Opening recipe: " + recipeName);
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
        // TODO: open the my recipes window(Maria)
    }

    @FXML
    private void clickShoppingList() {
        System.out.println("shopping list button clicked!");
        // TODO: open the shopping list window(Maria)
    }
}

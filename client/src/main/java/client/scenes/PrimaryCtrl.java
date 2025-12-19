package client.scenes;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class PrimaryCtrl {

    private Stage primaryStage;

    private Scene welcomeScene;
    private Scene recipesScene;
    private Scene ingredientsScene;


    public void init(Stage primaryStage,
                     Pair<WelcomeCtrl, Parent> welcome,
                     Pair<RecipesCtrl, Parent> recipes,
                     Pair<IngredientsCtrl, Parent> ingredients) {

        this.primaryStage = primaryStage;

        this.welcomeScene = new Scene(welcome.getValue());
        this.recipesScene = new Scene(recipes.getValue());
        this.ingredientsScene = new Scene(ingredients.getValue());

        showWelcome();
        primaryStage.show();
    }

    public void showWelcome() {
        primaryStage.setTitle("Welcome!");
        primaryStage.setScene(welcomeScene);
    }

    public void showRecipes() {
        primaryStage.setTitle("Recipes");
        primaryStage.setScene(recipesScene);
    }

    public void showIngredients() {
        primaryStage.setTitle("Ingredients");
        primaryStage.setScene(ingredientsScene);
    }
}

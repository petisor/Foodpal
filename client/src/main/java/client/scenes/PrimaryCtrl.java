package client.scenes;

import client.AddRecipeCtrl;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene myRecipesScene;

    public void init(Stage primaryStage, Pair<WelcomeCtrl, Parent> welcome, Pair<MyRecipesCtrl, Parent> myRecipes) {
        this.primaryStage=primaryStage;
        this.welcomeScene=new Scene(welcome.getValue());
        this.myRecipesScene=new Scene(myRecipes.getValue());
        showWelcome();
        primaryStage.show();
    }

    public void showWelcome() {
        primaryStage.setTitle("Welcome!");
        primaryStage.setScene(welcomeScene);
    }

    public void  showMyRecipes(){
        primaryStage.setTitle("My Recipes");
        primaryStage.setScene(myRecipesScene);
    }
}

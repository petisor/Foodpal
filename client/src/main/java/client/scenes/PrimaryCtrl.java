package client.scenes;


import client.MyFXML;
import com.google.inject.Inject;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.Locale;
import java.util.ResourceBundle;

public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene myRecipesScene;
    private final MyFXML myFXML;


    @Inject
    public PrimaryCtrl(MyFXML myFXML){
        this.myFXML=myFXML;
    }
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

    public void changeLanguage(Locale locale){
        try{
            ResourceBundle resourceBundle=ResourceBundle.getBundle("message", locale);
            var welcome=myFXML.load(WelcomeCtrl.class, resourceBundle, "client", "scenes", "Welcome");
            var recipes=myFXML.load(MyRecipesCtrl.class, resourceBundle, "client", "scenes", "MyRecipes.fxml");

            this.welcomeScene=new Scene(welcome.getValue());
            this.myRecipesScene=new Scene(recipes.getValue());

            if(primaryStage.getScene()== myRecipesScene){
                showMyRecipes();
            } else
            {
                showWelcome();
            }
        } catch (Exception e)
        {
            e.printStackTrace();
            System.err.println("Could not load language for: "+ locale);
        }
    }
}

package client.scenes;


import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.Locale;
import java.util.ResourceBundle;

public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene recipesScene;
    private Scene shoppingListScene;
    private Scene ingredientsScene;

    private ShoppingListCtrl shoppingListCtrl;

    public void init(Stage primaryStage,
                     Pair<WelcomeCtrl, Parent> welcome,
                     Pair<RecipesCtrl, Parent> recipes,
                     Pair<ShoppingListCtrl, Parent> shoppingList,
                     Pair<IngredientsCtrl, Parent> ingredients) {

        this.primaryStage = primaryStage;

        this.welcomeScene = new Scene(welcome.getValue());
        this.recipesScene = new Scene(recipes.getValue());
        this.shoppingListScene = new Scene(shoppingList.getValue());
        this.ingredientsScene = new Scene(ingredients.getValue());

        // Link controllers to primary control for scene switching
        recipes.getKey().setPrimaryCtrl(this);
        shoppingList.getKey().setPrimaryCtrl(this);

        this.setShoppingListCtrl(shoppingList.getKey());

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

    public void showShoppingList() {
        primaryStage.setTitle("Shopping List");
        if (shoppingListCtrl != null) {
            shoppingListCtrl.refreshListView();
        }
        primaryStage.setScene(shoppingListScene);
    }

    public void setShoppingListCtrl(ShoppingListCtrl shoppingListCtrl) {
        this.shoppingListCtrl = shoppingListCtrl;
    }

    public ShoppingListCtrl getShoppingListCtrl() {
        return shoppingListCtrl;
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

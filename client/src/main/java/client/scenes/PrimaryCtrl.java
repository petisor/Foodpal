package client.scenes;


import client.MyFXML;
import com.google.inject.Inject;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene recipesScene;
    private Scene shoppingListScene;
    private Scene ingredientsScene;

    private ShoppingListCtrl shoppingListCtrl;
    private RecipesCtrl recipesCtrl;
    private final MyFXML myFXML;
    private IngredientsCtrl ingredientsCtrl;

    @Inject
    public PrimaryCtrl(MyFXML myFXML){
        this.myFXML=myFXML;
    }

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

        recipes.getKey().setPrimaryCtrl(this);
        shoppingList.getKey().setPrimaryCtrl(this);

        this.setShoppingListCtrl(shoppingList.getKey());
        this.recipesCtrl = recipes.getKey();
        this.ingredientsCtrl = ingredients.getKey();

        showWelcome();
        primaryStage.show();
    }

    public void showWelcome() {
        primaryStage.setTitle("Welcome!");
        primaryStage.setScene(welcomeScene);
    }

    public void showRecipes() {
        recipesCtrl.setShowFavoritesOnly(false);
        recipesCtrl.clickRefresh();

        primaryStage.setTitle("Recipes");
        primaryStage.setScene(recipesScene);
    }

    public void showIngredients() {
        primaryStage.setTitle("Ingredients");
        if (ingredientsCtrl != null) {
            ingredientsCtrl.clickRefresh();
        }
        primaryStage.setScene(ingredientsScene);
    }

    public void showShoppingList() {
        primaryStage.setTitle("Shopping List");
        if (shoppingListCtrl != null) {
            shoppingListCtrl.refreshListView();
        }
        primaryStage.setScene(shoppingListScene);
    }

    public void showFavourites() {
        recipesCtrl.setShowFavoritesOnly(true);
        recipesCtrl.clickRefresh();

        primaryStage.setTitle("My Favourites");
        primaryStage.setScene(recipesScene);
    }

    public void setShoppingListCtrl(ShoppingListCtrl shoppingListCtrl) {
        this.shoppingListCtrl = shoppingListCtrl;
    }

    public ShoppingListCtrl getShoppingListCtrl() {
        return shoppingListCtrl;
    }

    public void changeLanguage(Locale locale){
        try{
            ResourceBundle resourceBundle=ResourceBundle.getBundle("client.messages", locale);

            Scene currentScene=primaryStage.getScene();
            boolean onRecipes= (currentScene==recipesScene);
            boolean onShopping= (currentScene==shoppingListScene);
            boolean onIngredients= (currentScene==ingredientsScene);

            var ingredients=myFXML.load(IngredientsCtrl.class, resourceBundle, "client", "scenes", "Ingredients.fxml");
            var shoppingList=myFXML.load(ShoppingListCtrl.class, resourceBundle, "client", "scenes", "ShoppingList.fxml");
            var welcome=myFXML.load(WelcomeCtrl.class, resourceBundle, "client", "scenes", "Welcome.fxml");
            var recipes=myFXML.load(RecipesCtrl.class, resourceBundle, "client", "scenes", "Recipes.fxml");

            this.ingredientsScene=new Scene(ingredients.getValue());
            this.welcomeScene=new Scene(welcome.getValue());
            this.recipesScene=new Scene(recipes.getValue());
            this.shoppingListScene=new Scene(shoppingList.getValue());

            recipes.getKey().setPrimaryCtrl(this);
            shoppingList.getKey().setPrimaryCtrl(this);
            ingredients.getKey().setPrimaryCtrl(this);

            if(onRecipes)
                showRecipes();
            else if(onShopping)
                showShoppingList();
            else if(onIngredients)
                showIngredients();
            else
                showWelcome();
        } catch (Exception e)
        {
            e.printStackTrace();
            System.err.println("Could not load language for: "+ locale);
        }
    }

    public MyFXML getMyFXML() {
        return myFXML;
    }

    public boolean showConfirmation(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText(message);
        alert.initOwner(primaryStage); // optional: owner window
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

}

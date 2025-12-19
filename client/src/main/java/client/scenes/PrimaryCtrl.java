package client.scenes;


import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene myRecipesScene;
    private Scene shoppingListScene;
    private ShoppingListCtrl shoppingListCtrl;

    public void init(Stage primaryStage, Pair<WelcomeCtrl, Parent> welcome, Pair<RecipesCtrl, Parent> myRecipes,Pair<ShoppingListCtrl, Parent> shoppingList) {
        this.primaryStage=primaryStage;
        this.welcomeScene=new Scene(welcome.getValue());
        this.myRecipesScene=new Scene(myRecipes.getValue());
        this.shoppingListScene = new Scene(shoppingList.getValue());

        shoppingList.getKey().setPrimaryCtrl(this);
        this.setShoppingListCtrl(shoppingList.getKey());

        myRecipes.getKey().setPrimaryCtrl(this);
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


}

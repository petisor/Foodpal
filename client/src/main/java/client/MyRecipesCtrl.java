package client;

import javafx.fxml.FXML;
import javafx.scene.control.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyRecipesCtrl{
    @FXML
    private ListView<String> recipeList;
    @FXML
    private Label recipeName;
    @FXML
    private ListView<String> ingredientList;
    @FXML
    private ListView<String> preparationList;
    @FXML
    private Button optionsButton;

    private ContextMenu recipeOptionsMenu;

    private final Map<String, Recipe> recipes=new HashMap<>();

    @FXML
    private void initialize(){
        addRecipeTemporary("Tomato Sauce",
                List.of("olive oil", "tomato", "salt"),
                List.of("Heat", "add tomato", "cook 20 mins"));
        addRecipeTemporary("Pizza Dough",
                List.of("flour", "salt", "water"),
                List.of("mix ingredients", "add water"));
        addRecipeTemporary("Baklava",
                List.of("ingredient1", "ingredient 2", "ingredient 3"),
                List.of("add 1", "mix 2 and 3"));

        recipeList.getItems().setAll(recipes.keySet());

        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observed, oldName, newName) -> showRecipe(newName)
        );

        if(!recipeList.getItems().isEmpty()){
            recipeList.getSelectionModel().selectFirst();
        }
        setupRecipeOptionsMenu();
    }

   @FXML
    private void clickRefresh(){
        System.out.println("Refresh button clicked");
    }

    @FXML
    private void clickAddRecipe(){
        System.out.println("Add Recipe button clicked");
    }
    @FXML
    private void clickDeleteRecipe(){
        System.out.println("Delete Recipe button clicked");
    }

    @FXML
    private void clickShoppingList(){
        System.out.println("Shopping list button clicked");
    }

    private void addRecipeTemporary(String name, List<String> ingredients, List <String> preparation){
        Recipe recipe=new Recipe(name, new ArrayList<>(ingredients), new ArrayList<>(preparation));
        recipes.put(name, recipe);
    }
    private void showRecipe(String name){
        if(name==null){
            recipeName.setText("");
            ingredientList.getItems().clear();
            preparationList.getItems().clear();
            return;
        }
        Recipe r=recipes.get(name);
        if(r==null){
            return;
        }

        recipeName.setText(r.name);
        ingredientList.getItems().setAll(r.ingredients);
        preparationList.getItems().setAll(r.preparation);
    }
    // method for setting up the options per recipe menu(opens when 3 dots in the top right is clicked)
    private void setupRecipeOptionsMenu() {
        MenuItem clone = new MenuItem("Clone");
        MenuItem download = new MenuItem("Download");

        clone.setOnAction(e -> System.out.println("Clone button clicked"));
        download.setOnAction(e -> System.out.println("Download clicked"));

        recipeOptionsMenu = new ContextMenu(clone, download);
    }
    //opens the recipe options
    @FXML
    private void openRecipeOptions() {
        //this sets the menu to align with the options button
        recipeOptionsMenu.show(optionsButton, javafx.geometry.Side.BOTTOM, 0, 0);
    }

    private static class Recipe {
        String name;
        List<String> ingredients;
        List<String> preparation;

        /** THIS IS A TEMPORARY CLASS because the Recipes class wasn't ready
         * and I wanted to make the scene as functional as I could
         * @param name
         * @param ingredients
         * @param preparation
         */
        public Recipe(String name, List<String> ingredients, List<String> preparation) {
            this.name = name;
            this.ingredients = ingredients;
            this.preparation = preparation;
        }
    }
}

package client.scenes;

import commons.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.geometry.Side;

import java.net.URL;
import java.util.*;

public class DBRecipesCtrl implements Initializable {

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

    private final Map<String, RecipeTemp> recipes = new HashMap<>();

    // hardcoded recipes
    NutritionalValue flourNV = new NutritionalValue(1.0, 10.0, 76.0);
    NutritionalValue eggNV   = new NutritionalValue(11.0, 13.0, 1.0);
    NutritionalValue milkNV  = new NutritionalValue(1.0, 3.0, 5.0);

    Ingredient flour = new Ingredient("Flour", flourNV);
    Ingredient eggs  = new Ingredient("Eggs", eggNV);
    Ingredient milk  = new Ingredient("Milk", milkNV);

    RecipeIngredient flourIngredient = new RecipeIngredient(200, flour, Unit.Gram);
    RecipeIngredient eggsIngredient  = new RecipeIngredient(2, eggs, Unit.Piece);
    RecipeIngredient milkIngredient  = new RecipeIngredient(250, milk, Unit.Milliliter);

    List<RecipeIngredient> ingredients = Arrays.asList(flourIngredient, eggsIngredient, milkIngredient);

    PreparationSteps steps = new PreparationSteps((ArrayList<String>) Arrays.asList(
            "Mix flour and eggs together.",
            "Slowly add milk while stirring.",
            "Heat a pan and pour in the batter.",
            "Cook until golden brown on both sides."
    ));

    Recipe pancakeRecipe = new Recipe("pizza","something",true,"me");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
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

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }

        setupRecipeOptionsMenu();
    }

    @FXML
    private void clickShoppingList(ActionEvent event) {
        System.out.println("Shopping list button clicked");
    }

    @FXML
    private void clickRefresh(ActionEvent event) {
        System.out.println("Refresh button clicked");
    }

    @FXML
    private void clickAddRecipe(ActionEvent event) {System.out.println("Add Recipe button clicked! Get Inspiration");}
    @FXML
    private void clickDeleteRecipe(ActionEvent event) {
        System.out.println("Delete Recipe button clicked");
    }

    @FXML
    private void openRecipeOptions(ActionEvent event) {
        recipeOptionsMenu.show(optionsButton, Side.BOTTOM, 0, 0);
    }

    private void addRecipeTemporary(String name, List<String> ingredients, List<String> preparation) {
        RecipeTemp recipe = new RecipeTemp(name, new ArrayList<>(ingredients), new ArrayList<>(preparation));
        recipes.put(name, recipe);
    }

    private void showRecipe(String name) {
        if (name == null) {
            recipeName.setText("");
            ingredientList.getItems().clear();
            preparationList.getItems().clear();
            return;
        }
        RecipeTemp r = recipes.get(name);
        if (r == null) return;

        recipeName.setText(r.name);
        ingredientList.getItems().setAll(r.ingredients);
        preparationList.getItems().setAll(r.preparation);
    }

    private void setupRecipeOptionsMenu() {
        MenuItem clone = new MenuItem("Clone");
        MenuItem download = new MenuItem("Download");

        clone.setOnAction(e -> System.out.println("Clone button clicked"));
        download.setOnAction(e -> pancakeRecipe.saveToDownloads());

        recipeOptionsMenu = new ContextMenu(clone, download);
    }

    private static class RecipeTemp {
        String name;
        List<String> ingredients;
        List<String> preparation;

        public RecipeTemp(String name, List<String> ingredients, List<String> preparation) {
            this.name = name;
            this.ingredients = ingredients;
            this.preparation = preparation;
        }
    }
}
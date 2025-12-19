package client.scenes;

import client.utils.ServerUtils;
import commons.*;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;


import java.io.IOException;
import java.util.*;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;


public class RecipesCtrl {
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
    @FXML
    private TextField searchField;

    private ContextMenu recipeOptionsMenu;

    private PrimaryCtrl primaryCtrl; // in order to be able to go back
    private final ServerUtils server;
    private final Add_Del_RecipeCtrl addDelRecipeCtrl;
    private final Edit_Update_RecipeCtrl editUpdateRecipeCtrl;

    private final Map<String,Recipe> recipeMap=new HashMap<>();//this uses the actual recipe class that is good

    @Inject // basic injection
    public RecipesCtrl(PrimaryCtrl primaryCtrl, ServerUtils server, Add_Del_RecipeCtrl addDelRecipeCtrl, Edit_Update_RecipeCtrl editUpdateRecipeCtrl) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.addDelRecipeCtrl = addDelRecipeCtrl;
        this.editUpdateRecipeCtrl = editUpdateRecipeCtrl;
    }

    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }


    //make clickBack work by binding it to primaryCtrl
    @FXML
    public void clickBack() {
        primaryCtrl.showWelcome();
    }

    @FXML
    private void initialize() {
        recipeList.getItems().clear();
        clickRefresh();

        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observed, oldName, newName) -> showRecipe(newName)
        );
        searchField.setOnAction(event -> searchRecipes());

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }

        setupRecipeOptionsMenu();
    }

   @FXML
    private void clickRefresh(){
        ArrayList<Recipe> retrievedRecipeList = server.getAllRecipesFromDatabase();
        recipeMap.clear();
        // without this it adds the newly added things again and again lol
        recipeList.getItems().clear();
        for(int i = 0; i < retrievedRecipeList.size(); i++){
            recipeMap.put(retrievedRecipeList.get(i).getTitle(), retrievedRecipeList.get(i));
            recipeList.getItems().add(retrievedRecipeList.get(i).getTitle());
        }
    }
    @FXML
    private void clickEditRecipe() {
        String selectedRecipe = recipeList.getSelectionModel().getSelectedItem();
        Recipe recipe = recipeMap.get(selectedRecipe);


        if (selectedRecipe != null) {
            Recipe r = editUpdateRecipeCtrl.editRecipe(recipe);

            if (r != null) {
                recipeMap.remove(selectedRecipe);
                recipeMap.put(r.getTitle(), r);
                clickRefresh();
            }
        }
    }
    @FXML
    private void clickAddRecipe(){
        Recipe r=addDelRecipeCtrl.addRecipeDetails();
        recipeMap.put(r.getTitle(), r);
        clickRefresh();
    }
    @FXML
    private void clickDeleteRecipe(){
        String selectedRecipe = recipeList.getSelectionModel().getSelectedItem();
        Recipe recipe=recipeMap.get(selectedRecipe);
        Add_Del_RecipeCtrl addDelRecipeCtrl =new Add_Del_RecipeCtrl();
        boolean ok=addDelRecipeCtrl.confirmDeleteRecipe(recipe);
        if(ok) {

            if (selectedRecipe != null) {
                System.out.println("Recipe selected: " + selectedRecipe);
                recipeMap.remove(selectedRecipe);
                recipeList.getItems().remove(selectedRecipe);

                if (!recipeList.getItems().isEmpty()) {
                    recipeList.getSelectionModel().selectFirst();
                } else {
                    showRecipe(null);
                }
            } else {
                System.out.println("No recipe is selected.");
            }
        }
    }

    @FXML
    private void clickShoppingList(){
        System.out.println("Shopping list button clicked");
    }

    @FXML
    private void clickAddIngredient() {
        System.out.println("Add Ingredient button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AddIngredient.fxml"));
            Parent root = loader.load();

            AddIngredient addIngredientCtrl = loader.getController();
            addIngredientCtrl.setMyRecipesCtrl(this);

            Stage stage = new Stage();
            stage.setTitle("Add ingredient");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddPreparation(){
        System.out.println("Add preparation step button clicked");
        try {
            // same implementation as in clickAddIngredient
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/addPreparationStep.fxml"));
            Parent root = loader.load();

            AddPreparationStepCtrl ctrl = loader.getController();
            ctrl.setMyRecipesCtrl(this);

            Stage stage = new Stage();
            stage.setTitle("Add Preparation Step");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void addIngredientToRecipe(String ingredient) {
        if (ingredient != null && !ingredient.isEmpty()) {
            ingredientList.getItems().add(ingredient);
        }
    }

    private Recipe getSelectedRecipe() {
        String title = recipeList.getSelectionModel().getSelectedItem();
        if(title != null && recipeMap.get(title) != null) {
            return recipeMap.get(title);
        }
        return null;
    }

    /**
     * This is to add the addition of user's step in the UI
     * @param step is the string user types in the addPrepStep field
     */
    public void addPreparationStep(String step) {
        if (step != null && !step.isEmpty()) {
            preparationList.getItems().add(step);
        }
    }

    private void showRecipe(String name){
        if(name==null){
            recipeName.setText("");
            ingredientList.getItems().clear();
            preparationList.getItems().clear();
            return;
        }

        Recipe r = recipeMap.get(name);
        if (r != null) {
            recipeName.setText(r.getTitle());

            // Show all ingredients
            if (r.getIngredients() != null) {
                for (Ingredient ing : r.getIngredients()) {
                    ingredientList.getItems().add( ing.getName());
                }
            }

            // Show all preparation steps
            if (r.getSteps() != null) {
                int stepNum = 1;
                for (PreparationStep step : r.getSteps()) {
                    preparationList.getItems().add(stepNum + ". " + step.getDescription());
                    stepNum++;
                }
            }
        }

        Recipe recipe = recipeMap.get(name);
        if(recipe != null){
            recipeName.setText(recipe.getTitle());
            if (recipe.getDescription() != null) {
                ingredientList.getItems().setAll(recipe.getDescription());
            } else {
                ingredientList.getItems().clear();
            }

            preparationList.getItems().clear();
        }
    }
    // method for setting up the options per recipe menu(opens when 3 dots in the top right is clicked)
    private void setupRecipeOptionsMenu() {
        MenuItem clone = new MenuItem("Clone");
        MenuItem download = new MenuItem("Download");

        clone.setOnAction(e -> System.out.println("Clone button clicked"));

        recipeOptionsMenu = new ContextMenu(clone, download);
    }
    //opens the recipe options
    @FXML
    private void openRecipeOptions() {
        //this sets the menu to align with the options button
        recipeOptionsMenu.show(optionsButton, javafx.geometry.Side.BOTTOM, 0, 0);
    }


    @FXML
    private void searchRecipes() {
        String text = searchField.getText().trim();

        if (text.isEmpty()) {
            recipeList.getItems().setAll(recipeMap.keySet());
        }
        try {
            var client = ClientBuilder.newClient();
            var target = client.target("http://localhost:8080/api/recipe/search")
                    .queryParam("search", text);

            List<Recipe> found = target
                    .request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Recipe>>() {});

            recipeList.getItems().clear();

            if(found.isEmpty()){
                recipeList.getItems().add("No recipes found");
            } else {
                for (Recipe recipe : found) {
                    recipeList.getItems().add(recipe.getTitle());
                }
            }
        } catch (Exception e) {
            recipeList.getItems().clear();
            recipeList.getItems().add("Error connecting to server");
            e.printStackTrace();
        }
    }

    /**
     * When adding ingredients from recipes the unit/amount is shown as "1 pcs"
     * This is because the ingredients in the recipes currently do not have an amount/unit option when adding them
     * once this gets fixed, the proper ingredient units/amount can be added instead of the hardcoded "1 pcs"
     */
    @FXML
    private void clickAddToShoppingList() {
        System.out.println("Add to shopping list clicked.");

        Recipe recipe = getSelectedRecipe();
        if (recipe == null) {
            System.out.println("No recipe selected.");
            return;
        }

        List<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients == null || ingredients.isEmpty()) {
            ingredients = new ArrayList<>();
            for (String name : ingredientList.getItems()) {
                if (name != null && !name.isBlank()) {
                    ingredients.add(new Ingredient(name.trim(), new NutritionalValue(0, 0, 0)));
                }
            }
        }

        // Add each ingredient manually (default 1 pc amount/unit because of no unit/amount for ingredients in a recipe)
        if (primaryCtrl != null && primaryCtrl.getShoppingListCtrl() != null) {
            ShoppingListCtrl shoppingListCtrl = primaryCtrl.getShoppingListCtrl();
            for (Ingredient ingredient : ingredients) {
                ShoppingItem item = new ShoppingItem(ingredient, 1, Unit.Piece);
                shoppingListCtrl.getShoppingList().addItem(item);
                shoppingListCtrl.getShoppingItems().add("1 " + Unit.Piece.getUnit() + " " + ingredient.getName());
            }
            shoppingListCtrl.refreshListView();
            System.out.println("Added ingredients from '" + recipe.getTitle() + "' to shopping list.");
        } else {
            System.out.println("ShoppingListCtrl not ready.");
        }
    }
}

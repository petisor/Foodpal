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
import java.net.URL;
import java.util.*;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;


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
    @FXML
    private TextField searchField;

    private ContextMenu recipeOptionsMenu;

    private final PrimaryCtrl primaryCtrl; // in order to be able to go back
    private final ServerUtils server;
    private final Add_Del_RecipeCtrl addDelRecipeCtrl;

    private final Map<String, RecipeTemp> recipes=new HashMap<>();//temporary class
    private final Map<String,Recipe> recipeMap=new HashMap<>();//this uses the actual recipe class that is good


    //-------------------------------------------------------------------------------
    //hardcodes a recipe in for testing download functionality
    // can be deleted when we have adding recipes
    NutritionalValue flourNV = new NutritionalValue(1.0, 10.0, 76.0);
    NutritionalValue eggNV   = new NutritionalValue(11.0, 13.0, 1.0);
    NutritionalValue milkNV  = new NutritionalValue(1.0, 3.0, 5.0);

    // Create Ingredients
    Ingredient flour = new Ingredient("Flour", flourNV);
    Ingredient eggs  = new Ingredient("Eggs", eggNV);
    Ingredient milk  = new Ingredient("Milk", milkNV);

    // Create RecipeIngredients
    RecipeIngredient flourIngredient = new RecipeIngredient(200, flour, Unit.Gram);
    RecipeIngredient eggsIngredient  = new RecipeIngredient(2, eggs, Unit.Piece);
    RecipeIngredient milkIngredient  = new RecipeIngredient(250, milk, Unit.Milliliter);

    List<RecipeIngredient> ingredients = Arrays.asList(
            flourIngredient,
            eggsIngredient,
            milkIngredient
    );

    // Create PreparationSteps
    PreparationSteps steps = new PreparationSteps(
                new ArrayList<>(Arrays.asList(
                    "Mix flour and eggs together.",
                    "Slowly add milk while stirring.",
                    "Heat a pan and pour in the batter.",
                    "Cook until golden brown on both sides."
            ))
    );

    // Create Recipe
    Recipe pancakeRecipe = new Recipe(
            "pizza","something",true,"me"
    );
    //-----------------------------------------------------------------------------------
    @Inject // basic injection
    public MyRecipesCtrl(PrimaryCtrl primaryCtrl, ServerUtils server, Add_Del_RecipeCtrl addDelRecipeCtrl) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.addDelRecipeCtrl = addDelRecipeCtrl;
    }

    //make clickBack work by binding it to primaryCtrl
    @FXML
    public void clickBack() {
        primaryCtrl.showWelcome();
    }

    @FXML
    private void initialize(){

        // automatically click the refresh button to retrieve the current data from the server
        recipeList.getItems().clear();
        clickRefresh();


        //hardcode stuff to the actual recipe class to check if it works or not
        NutritionalValue iceCreamNV = new NutritionalValue(1.0, 10.0, 42.0);
        Ingredient iceCream = new Ingredient("Ice Cream", iceCreamNV);
        RecipeIngredient iceCreamIngredient = new RecipeIngredient(50, iceCream, Unit.Milliliter);
        Recipe testRecipe = new Recipe("Cool Ice Cream", iceCreamIngredient.toString(), true, "Gumball");
        // Testing for recipeMap with Cool Ice Cream
        // Sending it to the database, this creates a pop-up everytime
        // we open it but it is okay just to test for now,
        // hardcoded recipes are going to be deleted later on
        addDelRecipeCtrl.sendPost(testRecipe);
        recipeMap.put(testRecipe.getTitle(), testRecipe);
        recipeList.getItems().add(testRecipe.getTitle());
        if (!recipes.isEmpty()) {
            recipeList.getItems().addAll(recipes.keySet());
        }

        //recipeList.getItems().add(testRecipe.getTitle());
        //showRecipe(testRecipe.getTitle());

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
    private void clickAddRecipe(){
        addDelRecipeCtrl.addRecipeDetails();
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
        RecipeTemp r=recipes.get(name);
        if(r!=null){
            recipeName.setText(r.name);
            ingredientList.getItems().setAll(r.ingredients);
            preparationList.getItems().setAll(r.preparation);
            return;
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
        download.setOnAction(e -> pancakeRecipe.saveToDownloads());

        recipeOptionsMenu = new ContextMenu(clone, download);
    }
    //opens the recipe options
    @FXML
    private void openRecipeOptions() {
        //this sets the menu to align with the options button
        recipeOptionsMenu.show(optionsButton, javafx.geometry.Side.BOTTOM, 0, 0);
    }

    private static class RecipeTemp {
        String name;
        List<String> ingredients;
        List<String> preparation;

        /** THIS IS A TEMPORARY CLASS because the Recipes class wasn't ready
         * and I wanted to make the scene as functional as I could
         * @param name
         * @param ingredients
         * @param preparation
         */
        public RecipeTemp(String name, List<String> ingredients, List<String> preparation) {
            this.name = name;
            this.ingredients = ingredients;
            this.preparation = preparation;
        }
    }

    @FXML
    private void searchRecipes() {
        String text = searchField.getText().trim();

        if (text.isEmpty()) {
            recipeList.getItems().setAll(recipes.keySet());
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
    private void addRecipeTemporary(String name, List<String> ingredients, List <String> preparation){
        RecipeTemp recipe=new RecipeTemp(name, new ArrayList<>(ingredients), new ArrayList<>(preparation));
        recipes.put(name, recipe);
    }
}

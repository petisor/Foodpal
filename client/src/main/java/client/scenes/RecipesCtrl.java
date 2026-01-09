package client.scenes;

import client.utils.ConfigService;
import client.utils.ServerUtils;
import commons.*;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.net.URL;
import java.util.*;
import com.deepl.api.Translator;
import com.deepl.api.TextResult;

public class RecipesCtrl implements Initializable {

    private final PrimaryCtrl primaryCtrl; // For navigation
    private final ServerUtils server;
    private final Add_Del_RecipeCtrl addDelRecipeCtrl;
    private final Edit_Update_RecipeCtrl editUpdateRecipeCtrl;
    //private final Map<String, Recipe> recipeMap = new HashMap<>();
    private final Map<String, String> translationCache=new HashMap<>();
    private Translator translator;
    private final ConfigService configService;

    @FXML
    private ListView<Recipe> recipeList;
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

    @FXML
    private MenuButton language;

    private Locale currentLocale = Locale.ENGLISH;

    private ContextMenu recipeOptionsMenu;

    @Inject
    public RecipesCtrl(PrimaryCtrl primaryCtrl,
                       ServerUtils server,
                       Add_Del_RecipeCtrl addDelRecipeCtrl,
                       Edit_Update_RecipeCtrl editUpdateRecipeCtrl,
                       ConfigService configService) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.addDelRecipeCtrl = addDelRecipeCtrl;
        this.editUpdateRecipeCtrl = editUpdateRecipeCtrl;
        this.configService = configService;
    }

    // Navigation
    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl) {
        // Not really needed since it's final, but useful for testing
    }

    @FXML
    public void clickBack() {
        primaryCtrl.showWelcome();
    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {
        recipeList.setCellFactory(param -> new ListCell<Recipe>() {
            @Override
            protected void updateItem(Recipe item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    // I think with this it will both work on new languages
                    // and I need this to add the star since now the favorites works
                    // with id instead of names
                    String displayName = translateTitle(item.getTitle(), currentLocale);
                    if (item.isFavorite()) {
                        displayName += " ★";
                    }
                    setText(displayName);
                }
            }
        });

        if(recipeList!=null){
            recipeList.getItems().clear();
            clickRefresh();
        }

        // Star part is handled above
        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observed, oldRecipe, newRecipe) -> showRecipe(newRecipe)
        );

        searchField.setOnAction(event -> searchRecipes());

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }

        setupRecipeOptionsMenu();
        setupLanguageSwitch(resourceBundle);
    }

    private void setupLanguageSwitch(ResourceBundle resourceBundle) {
        if(resourceBundle!=null){
            language.setText(resourceBundle.getLocale().getDisplayLanguage());
        }

        MenuItem english=new MenuItem("English");
        MenuItem dutch=new MenuItem("Dutch");
        MenuItem romanian=new MenuItem("Romanian");

        english.setOnAction(e -> primaryCtrl.changeLanguage(new Locale("en")));
        dutch.setOnAction(e -> primaryCtrl.changeLanguage(new Locale("nl")));
        romanian.setOnAction(e -> primaryCtrl.changeLanguage((new Locale("ro"))));

        language.getItems().setAll(english, dutch, romanian);
    }


    @FXML
    private void clickRefresh() {
        ArrayList<Recipe> retrievedRecipeList = server.getAllRecipesFromDatabase();
        // recipeMap.clear();
        recipeList.getItems().clear();

        if (language != null && language.getText().equalsIgnoreCase("Dutch")) {
            currentLocale = new Locale("nl");
        }
        else if (language != null && language.getText().equalsIgnoreCase("Romanian")) {
            currentLocale = new Locale("ro");
        }
        else {
            currentLocale = Locale.ENGLISH;
        }

        for (Recipe recipe : retrievedRecipeList) {
            // This now works with id instead of name
            if (configService.getConfig().isFavorite(recipe.getId())) {
                recipe.setFavorite(true);
            }
            // Directly adding the object
            recipeList.getItems().add(recipe);
        }

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void clickEditRecipe() {
        Recipe selectedRecipe = getSelectedRecipe();
        if (selectedRecipe == null) {
            return;
        }

        Recipe updated = editUpdateRecipeCtrl.editRecipe(selectedRecipe);

        // Click refresh should do
        if (updated != null) {
            clickRefresh();
        }
    }

    @FXML
    private void clickAddRecipe() {
        Recipe r = addDelRecipeCtrl.addRecipeDetails();
        clickRefresh();
    }

    @FXML
    private void clickDeleteRecipe() {
        Recipe selectedRecipe = getSelectedRecipe();
        if (selectedRecipe == null) {
            System.out.println("No recipe selected.");
            return;
        }

        boolean ok = addDelRecipeCtrl.confirmDeleteRecipe(selectedRecipe);

        if (ok) {
            recipeList.getItems().remove(selectedRecipe);
            if (!recipeList.getItems().isEmpty()) {
                recipeList.getSelectionModel().selectFirst();
            } else {
                showRecipe(null);
            }
        }
    }

    @FXML
    private void clickShoppingList() {
        primaryCtrl.showShoppingList();
    }

    @FXML
    private void clickAddIngredient() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AddIngredientToRecipe.fxml"));
            Parent root = loader.load();

            AddIngredientToRecipe addIngredientToRecipeCtrl = loader.getController();
            addIngredientToRecipeCtrl.setMyRecipesCtrl(this);

            Stage stage = new Stage();
            stage.setTitle("Add ingredient");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAddPreparation() {
        try {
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

    @FXML
    private void clickToggleFavorite() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            return;
        }
        boolean isNowFav = configService.toggleFavorite(selected.getId());
        // we need this because we want to see the change when we favorite
        // something, the star should appear with this
        selected.setFavorite(isNowFav);
        recipeList.refresh();
    }

    public void addIngredientToRecipe(String ingredient) {
        if (ingredient != null && !ingredient.isEmpty()) {
            ingredientList.getItems().add(ingredient);
        }
    }

    private Recipe getSelectedRecipe() {
        // I believe with only this it should work
        return recipeList.getSelectionModel().getSelectedItem();
    }

    public void addPreparationStep(String step) {
        if (step != null && !step.isEmpty()) {
            preparationList.getItems().add(step);
        }
    }

    private void showRecipe(Recipe recipe) {
        recipeName.setText("");
        ingredientList.getItems().clear();
        preparationList.getItems().clear();
        if (recipe == null) {
            return;
        }


        recipeName.setText(recipe.getTitle());

        if (recipe.getIngredients() != null) {
            for (Ingredient ing : recipe.getIngredients()) {
                ingredientList.getItems().add(ing.getName());
            }
        }

        if (recipe.getSteps() != null) {
            int stepNum = 1;
            for (PreparationStep step : recipe.getSteps()) {
                preparationList.getItems().add(stepNum + ". " + step.getDescription());
                stepNum++;
            }
        }
    }

    private void setupRecipeOptionsMenu() {
        MenuItem clone = new MenuItem("Clone");
        MenuItem download = new MenuItem("Download");
        // we can put favoruting to a different place but this works for now
        MenuItem favorite = new MenuItem("Toggle Favorite");


        clone.setOnAction(e -> clickClone());
        favorite.setOnAction(e -> clickToggleFavorite());

        recipeOptionsMenu = new ContextMenu(clone, download, favorite);
    }

    private void clickClone() {
        Recipe currentRecipe = getSelectedRecipe();
        if (currentRecipe == null) {
            System.out.println("Cannot clone null recipe");
            return;
        }

        Recipe clonedRecipe = addDelRecipeCtrl.cloneRecipe(currentRecipe);
        clickRefresh();
    }

    @FXML
    private void openRecipeOptions() {
        recipeOptionsMenu.show(optionsButton, javafx.geometry.Side.BOTTOM, 0, 0);
    }

    @FXML
    private void searchRecipes() {
        String text = searchField.getText().trim();

        if (text.isEmpty()) {
            // Refreshing fixes this
            clickRefresh();
            return;
        }

        try {
            var client = ClientBuilder.newClient();
            var target = client.target("http://localhost:8080/api/recipe/search")
                    .queryParam("search", text);

            List<Recipe> found = target
                    .request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Recipe>>() {});

            recipeList.getItems().clear();
            if (!found.isEmpty()) {
                for (Recipe recipe : found) {
                    // Works with id now
                    if (configService.getConfig().isFavorite(recipe.getId())) {
                        recipe.setFavorite(true);
                    }
                    recipeList.getItems().add(recipe);
                }
            }
        } catch (Exception e) {
            System.out.println("Error connecting to server");
            e.printStackTrace();

            // Basic alert system
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Connection Error");
            alert.setHeaderText("Could not search recipes");
            alert.setContentText("Unable to connect to the server. Please check if the server is running.");
            alert.showAndWait();
        }
    }

    /**
     * When adding ingredients from recipes, the unit/amount is shown as "1 pcs".
     * This is temporary until recipes have proper unit/amount fields.
     */
    @FXML
    private void clickAddToShoppingList() {
        System.out.println("Add to shopping list clicked.");

        Recipe recipe = getSelectedRecipe();
        if (recipe == null) {
            System.out.println("No recipe selected.");
            return;
        }

        List<Ingredient> ingredients = (List<Ingredient>) recipe.getIngredients();
        if (ingredients == null || ingredients.isEmpty()) {
            ingredients = new ArrayList<>();
            for (String name : ingredientList.getItems()) {
                if (name != null && !name.isBlank()) {
                    ingredients.add(new Ingredient(name.trim(), new NutritionalValue(0, 0, 0)));
                }
            }
        }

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

    private String translateTitle(String text, Locale locale){
        if(text==null || text.isEmpty())
            return "";

        if(locale.getLanguage().equals("en"))
            return text;

        String cacheKey=locale.getLanguage()+":"+text;
        if(translationCache.containsKey(cacheKey)){
            return translationCache.get(cacheKey);
        }

        try{
            if(translator==null)
                translator=new Translator("896ce36f-3671-4891-b615-c1f16494872f:fx");
            TextResult result=translator.translateText(text, "en", locale.getLanguage());
            String translated=result.getText();
            translationCache.put(cacheKey, translated);
            return translated;
        } catch (Exception e){
            e.printStackTrace();
            return text;
        }

    }
}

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
import javafx.stage.Modality;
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
    private final Map<String, Recipe> recipeMap = new HashMap<>();
    private final ConfigService configService;
    private Translator translator;
    private final Map<String, String> translationCache = new HashMap<>();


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

    @FXML
    private MenuButton language;
    @FXML
    private TextField servingsField;
    @FXML
    private TextField scaleField;


    //UI for filtering languages
    @FXML
    private MenuButton languageFilter;
    @FXML
    private CheckMenuItem filterEnglish;
    @FXML
    private CheckMenuItem filterDutch;
    @FXML
    private CheckMenuItem filterRomanian;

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

        if(recipeList!=null){
            recipeList.getItems().clear();
            clickRefresh();
        }

        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observed, oldName, newName) -> {
                    if (newName == null) {
                        return;
                    }
                    // We have to do this or else the initialize method breaks with the stars
                    // basically we are cleaning up the stars for here
                    // this does not do anything else if it not favorited beacuse
                    // recipes without favorites won't have stars
                    String cleanName = newName.replace("★ ", "");
                    showRecipe(cleanName);
                }
        );
        searchField.setOnAction(event -> searchRecipes());

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }
        filterListener();
        setupRecipeOptionsMenu(resourceBundle);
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

    private void filterListener(){
        if(filterEnglish!=null)
            filterEnglish.setSelected(true);
        if(filterDutch!=null)
            filterDutch.setSelected(true);
        if(filterRomanian!=null)
            filterRomanian.setSelected(true);

        if(filterEnglish!=null)
            filterEnglish.selectedProperty().addListener(
                    (obs, oldName, newName) -> applyFilter());
        if(filterDutch!=null)
            filterDutch.selectedProperty().addListener(
                    (obs, oldName, newName) -> applyFilter());
        if(filterRomanian!=null)
            filterRomanian.selectedProperty().addListener(
                    (obs, oldName, newName) -> applyFilter());
    }

    public void applyFilter(){
        recipeList.getItems().clear();
        List<String> selectedLanguages= new ArrayList<>();
        if(filterEnglish!=null && filterEnglish.isSelected())
            selectedLanguages.add("English");
        if(filterDutch!=null && filterDutch.isSelected())
            selectedLanguages.add("Dutch");
        if(filterRomanian!=null && filterRomanian.isSelected())
            selectedLanguages.add("Romanian");

        for(Recipe recipe: recipeMap.values()){
            String lg=recipe.getLanguage();
            if(lg==null)
                lg="English";
            if(selectedLanguages.contains(lg)){
                String displayName=recipe.getTitle();
                // this is to show the recipe is favorited (at least for now)
                if(recipe.isFavorite()){
                    displayName += " ★";
                }

                recipeList.getItems().add(displayName);
            }
        }
    }

    @FXML
    public void clickRefresh() {
        //get the list of recipes from the server
        ArrayList<Recipe> retrievedRecipeList = server.getAllRecipesFromDatabase();
        recipeMap.clear();
        recipeList.getItems().clear();

        Locale currentLocale=Locale.ENGLISH;
        if (language != null && language.getText().equalsIgnoreCase("Dutch")) currentLocale = new Locale("nl");
        if (language != null && language.getText().equalsIgnoreCase("Romanian")) currentLocale = new Locale("ro");
        for (Recipe recipe : retrievedRecipeList) {
            // this needs to be added since everytime the refresh happens,
            // it should check if there is a change in the favorites
            // or no (for example the config file might be changed)
            // and refresh button should make this visible
            if (configService.getConfig().isFavorite(recipe.getId())) {
                recipe.setFavorite(true);
            }

            recipeMap.put(recipe.getTitle(), recipe);
            String displayName=recipe.getTitle();
            // this is to show the recipe is favorited (at least for now)
            if(recipe.isFavorite()){
                displayName += " ★";
            }

            recipeList.getItems().add(displayName);
        }
        applyFilter();
    }

    @FXML
    private void clickEditRecipe() {
        String selectedRecipe = recipeList.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null) return;

        Recipe recipe = recipeMap.get(selectedRecipe);
        Recipe updated = editUpdateRecipeCtrl.editRecipe(recipe);

        if (updated != null) {
            recipeMap.put(updated.getTitle(), updated);
            clickRefresh();
        }
    }

    @FXML
    private void clickAddRecipe() {
        Recipe r = addDelRecipeCtrl.addRecipeDetails();
        recipeMap.put(r.getTitle(), r);
        clickRefresh();
    }

    @FXML
    private void clickDeleteRecipe() {
        String selectedRecipe = recipeList.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null) {
            System.out.println("No recipe selected.");
            return;
        }

        Recipe recipe = recipeMap.get(selectedRecipe);
        Add_Del_RecipeCtrl addDelRecipeCtrl = new Add_Del_RecipeCtrl();
        boolean ok = addDelRecipeCtrl.confirmDeleteRecipe(recipe);

        if (ok) {
            recipeMap.remove(selectedRecipe);
            recipeList.getItems().remove(selectedRecipe);
            if (!recipeList.getItems().isEmpty())
                recipeList.getSelectionModel().selectFirst();
            else showRecipe(null);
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
        Recipe selected=getSelectedRecipe();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/addPreparationStep.fxml"));
            Parent root = loader.load();

            AddPreparationStepCtrl ctrl = loader.getController();
            ctrl.setMyRecipesCtrl(this);
            ctrl.setRecipe(selected);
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
        selected.setFavorite(configService.toggleFavorite(selected.getId()));
        // we need this because we want to see the change when we favorite
        // something
        clickRefresh();
    }

    public void addIngredientToRecipe(String ingredient) {
        Recipe recipe = getSelectedRecipe();
        if (ingredient != null && !ingredient.isEmpty()) {
            ingredientList.getItems().add(ingredient);
            NutritionalValue nt=new NutritionalValue(0,0,0);
            Ingredient ingredient1=new Ingredient(ingredient,nt);
            recipeMap.put(recipe.getTitle(), recipe);
        }

        Recipe currentRecipe=getSelectedRecipe();
        if(currentRecipe!=null)
        {
            Ingredient newIngredient=new Ingredient(ingredient, new NutritionalValue(0, 0, 0));
            currentRecipe.addIngredient(newIngredient);
        }
    }

    private Recipe getSelectedRecipe() {
        String title = recipeList.getSelectionModel().getSelectedItem();
        if(title == null) {
            return null;
        }
        // we also have to clean here
        String cleanTitle = title.replace(" ★", "");
        return recipeMap.get(cleanTitle);
    }

    public void addPreparationStep(String step) {
        //for updating the UI
        if (step != null && !step.isEmpty()) {
            preparationList.getItems().add(step);
        }
        //adding the preparation step in the selected recipe
        Recipe currentRecipe= getSelectedRecipe();
        if(currentRecipe!=null){
            PreparationStep preparationStep= new PreparationStep(step);
            currentRecipe.getSteps().add(preparationStep);
          //  preparationStep.setRecipe(currentRecipe); // we do this so they are both related to one another
        }
    }

    public void showRecipe(String name) {
        recipeName.setText("");
        ingredientList.getItems().clear();
        preparationList.getItems().clear();

        if (name == null) return;

        Recipe recipe = recipeMap.get(name);
        if (recipe == null) return;

        recipeName.setText(recipe.getTitle());

        if (recipe.getIngredients() != null) {
            for (Ingredient ing : recipe.getIngredients()) {
                String display = normalizeUnitDisplay(ing.getName());
                ingredientList.getItems().add(display);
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

    private void setupRecipeOptionsMenu(ResourceBundle resourceBundle) {
        //default english text in case the bundle doesn't work
        String cloneText= "Clone";
        String downloadText="Download";
        String favoriteText="Toggle Favorite";

        if(resourceBundle!=null){
            cloneText=resourceBundle.getString("menu.clone");
            downloadText=resourceBundle.getString("menu.download");
            favoriteText=resourceBundle.getString("menu.favorite");
        }

        MenuItem clone = new MenuItem(cloneText);
        MenuItem download = new MenuItem(downloadText);
        // we can put favoruting to a different place but this works for now
        MenuItem favorite = new MenuItem(favoriteText);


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
        recipeMap.put(clonedRecipe.getTitle(), clonedRecipe);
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
            recipeList.getItems().setAll(recipeMap.keySet());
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
            if (found.isEmpty()) {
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
     * When adding ingredients from recipes, the unit/amount is shown as "1 pcs".
     * This is temporary until recipes have proper unit/amount fields.
     */
    @FXML
    private void clickAddToShoppingList() {
        Recipe recipeThis = getSelectedRecipe();
        if (recipeThis == null) {
            System.out.println("No recipe selected.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("RecipeToShopping.fxml")
            );
            Parent root = loader.load();

            RecipeToShoppingOverviewCtrl ctrl = loader.getController();

            ctrl.setRecipe(recipeThis);
            ctrl.setShoppingListCtrl(primaryCtrl.getShoppingListCtrl());

            Stage popupStage = new Stage();
            popupStage.setTitle("Ingredients for " + recipeThis.getTitle());
            popupStage.setScene(new Scene(root));
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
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
                translator =new Translator("896ce36f-3671-4891-b615-c1f16494872f:fx");
            TextResult result= translator.translateText(text, "en", locale.getLanguage());
            String translated=result.getText();
            translationCache.put(cacheKey, translated);
            return translated;
        } catch (Exception e){
            e.printStackTrace();
            return text;
        }

    }


    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void refreshIngredientDisplay(Recipe recipe) {
        ingredientList.getItems().clear();
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing == null || ing.getName() == null) continue;
            String display = normalizeUnitDisplay(ing.getName());
            ingredientList.getItems().add(display);
        }
    }

    public void clickApplyScale() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert("No recipe selected", "Please select a recipe first.");
            return;
        }

        try {
            double factor = Double.parseDouble(scaleField.getText());
            int servings = Integer.parseInt(servingsField.getText());

            if (factor <= 0 || servings <= 0) {
                showAlert("Invalid input", "Values must be positive.");
                return;
            }

            selected.setScaleFactor(factor);
            selected.setServings(servings);

            NutritionalValue scaled = selected.getScaledNutritionalValue();
            showAlert(
                    "Scaled values",
                    String.format(
                            "Per serving (x%.1f scale, %d servings): %.1f kcal, %.1f g fat, %.1f g protein, %.1f g carbs",
                            factor,
                            servings,
                            scaled.getKcal(),
                            scaled.getFat(),
                            scaled.getProtein(),
                            scaled.getCarbohydrates()
                    ));
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numeric values.");

        }
    }

    @FXML
    private void clickResetScale() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert("No recipe selected", "Please select a recipe first.");
            return;
        }

        selected.resetScaling();
        scaleField.clear();
        servingsField.clear();
        showAlert("Reset", "Scaling has been reset to default");
    }

    /**
     * Helper method for normalizing units
     * @param ingredientLine Gets an ingredient line that has its unit and value
     * @return returns an ingredient line with its normalized value if normalization applies
     */
    private String normalizeUnitDisplay(String ingredientLine) {
        if (ingredientLine == null) return "";

        String lower = ingredientLine.toLowerCase().trim();

        try {
            if(lower.contains(" g")) {
                double value = Double.parseDouble(lower.split(" ")[0]);
                if (value >= 1000) {
                    value/= 1000;
                    return String.format("%.2f kg %s",
                            value, ingredientLine.substring(ingredientLine.indexOf("g") + 1).trim());
                }
            }

            if(lower.contains(" ml")) {
                double value = Double.parseDouble(lower.split(" ")[0]);
                if (value >= 1000) {
                    value/= 1000;
                    return String.format("%.2f l %s",
                            value, ingredientLine.substring(ingredientLine.indexOf("ml") + 2).trim());
                }
            }

            if(lower.contains(" kg")) {
                double value = Double.parseDouble(lower.split(" ")[0]);
                if (value < 1) {
                    value *= 1000;
                    return String.format("%.2f g %s",
                            value, ingredientLine.substring(ingredientLine.indexOf("kg") + 2).trim());
                }
            }

            if(lower.contains(" l")) {
                double value = Double.parseDouble(lower.split(" ")[0]);
                if (value < 1) {
                    value *= 1000;
                    return String.format("%.2f ml %s",
                            value, ingredientLine.substring(ingredientLine.indexOf("l") + 1).trim());
                }
            }
        } catch (Exception e) {
            showAlert("Error normalizing", "Please try again");
        }
        return ingredientLine;
    }
}

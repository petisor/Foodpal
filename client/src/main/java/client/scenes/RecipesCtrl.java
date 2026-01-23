package client.scenes;

import client.utils.ClientConfig;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import client.utils.WebSocketClient;
import commons.*;
import com.google.inject.Inject;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.input.KeyCode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.net.URL;
import java.util.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.inject.Injector;


import javafx.application.Platform;





public class RecipesCtrl implements Initializable {

    private final PrimaryCtrl primaryCtrl; // For navigation
    private final ServerUtils server;
    private final Add_Del_RecipeCtrl addDelRecipeCtrl;
    private final Add_Del_IngredientCtrl addDelIngredientCtrl;
    private final Edit_Update_RecipeCtrl editUpdateRecipeCtrl;
    private final Map<String, Recipe> recipeMap = new HashMap<>();
    private final ConfigService configService;
    private final Set<Long> locallyDeletedRecipeIds = new HashSet<>();
    private final WebSocketClient webSocketClient;

    @Inject
    private Injector injector;

    @FXML
    private ListView<Recipe> recipeList;
    @FXML
    private Label recipeName;
    @FXML
    private Button favButton;
    @FXML
    private ListView<RecipeIngredient> ingredientList;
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
    @FXML
    private CheckMenuItem filterGerman;
    @FXML
    private CheckMenuItem filterSpanish;

    //buttons for subscribing to websocket service
    @FXML
    private MenuButton subscribeMenu;
    @FXML
    private CheckMenuItem subscribeRecipe;
    @FXML
    private CheckMenuItem subscribeIngredients;
    @FXML
    private CheckMenuItem subscribePrepSteps;


    @FXML
    private MenuButton mealTypeFilter;
    @FXML
    private CheckMenuItem filterBreakfast;
    @FXML
    private CheckMenuItem filterLunch;
    @FXML
    private CheckMenuItem filterDinner;
    @FXML
    private CheckMenuItem filterSnack;


    private ResourceBundle resourceBundle;
    private Locale currentLocale;

    private ContextMenu recipeOptionsMenu;

    private boolean showFavoritesOnly = false;


    @Inject
    public RecipesCtrl(PrimaryCtrl primaryCtrl,
                       ServerUtils server,
                       Add_Del_RecipeCtrl addDelRecipeCtrl,
                       Edit_Update_RecipeCtrl editUpdateRecipeCtrl,
                       Add_Del_IngredientCtrl addDelIngredientCtrl,
                       ConfigService configService,
                       WebSocketClient webSocketClient) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.addDelRecipeCtrl = addDelRecipeCtrl;
        this.editUpdateRecipeCtrl = editUpdateRecipeCtrl;
        this.addDelIngredientCtrl= addDelIngredientCtrl;
        this.configService = configService;
        this.webSocketClient = webSocketClient;
    }

    public void setShowFavoritesOnly(boolean showFavoritesOnly) {
        this.showFavoritesOnly = showFavoritesOnly;
        clickRefresh();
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
        this.resourceBundle=resourceBundle;

        String lang=configService.getConfig().getAppLanguage();
        this.currentLocale=new Locale(lang);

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
                    String displayName = item.getTitle();
                    if (item.isFavorite()) {
                        displayName += " ★";
                    }
                    setText(displayName);
                }
            }
        });
        ingredientList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(RecipeIngredient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(normalizeUnitDisplay(item));
                }
            }
        });

        if(recipeList!=null){
            recipeList.getItems().clear();

            Platform.runLater(() -> {
                try {
                    clickRefresh();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(resourceBundle.getString("title.server_error"), resourceBundle.getString("alert.no_load_recipe"));
                }
            });
        }

        // Star part is handled above
        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observed, oldRecipe, newRecipe) -> showRecipe(newRecipe)
        );

        searchField.setOnAction(event -> searchRecipes());
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                searchField.clear();
                clickRefresh();
                recipeList.requestFocus();
                e.consume();
            }
        });

        if (!recipeList.getItems().isEmpty()) {
            recipeList.getSelectionModel().selectFirst();
        }
        filterListener();
        setupRecipeOptionsMenu(resourceBundle);
        setupLanguageSwitch(resourceBundle);


        setupSubscriptionDropdown();

        if (subscribeRecipe != null) subscribeRecipe.setSelected(true);
        if (subscribeIngredients != null) subscribeIngredients.setSelected(true);
        if (subscribePrepSteps != null) subscribePrepSteps.setSelected(true);

        System.out.println("WebSocket subscriptions ON by default: list + ingredients + steps");



        servingsField.setOnAction(e -> clickApplyScale());
        scaleField.setOnAction(e -> clickApplyScale());

        filterBreakfast.setSelected(true);
        filterLunch.setSelected(true);
        filterDinner.setSelected(true);
        filterSnack.setSelected(true);

        filterBreakfast.selectedProperty().addListener((obs, oldV, newV) -> applyFilter());
        filterLunch.selectedProperty().addListener((obs, oldV, newV) -> applyFilter());
        filterDinner.selectedProperty().addListener((obs, oldV, newV) -> applyFilter());
        filterSnack.selectedProperty().addListener((obs, oldV, newV) -> applyFilter());

        setupRecipeOptionsMenu(resourceBundle);

    }
    private void setupSubscriptionDropdown() {
        if (webSocketClient == null) return;
        if (subscribeMenu == null || subscribeIngredients == null || subscribeRecipe == null || subscribePrepSteps == null) return;        String recipesLabel="Recipes";
        String ingredientsLabel="Ingredients";
        String prepLabel="Preparation Steps";
        if (this.resourceBundle!=null) {
            if(this.resourceBundle.containsKey("checkbox.recipes"))
                recipesLabel=this.resourceBundle.getString("checkbox.recipes");
            if( this.resourceBundle.containsKey("checkbox.ingredients"))
                ingredientsLabel=this.resourceBundle.getString("checkbox.ingredients");
            if( this.resourceBundle.containsKey("checkbox.prep_steps"))
                prepLabel=this.resourceBundle.getString("checkbox.prep_steps");
        }
        subscribeRecipe.setText(recipesLabel);
        subscribeIngredients.setText(ingredientsLabel);
        subscribePrepSteps.setText(prepLabel);
        // Set up listeners for subscribe/unsubscribe
        subscribeRecipe.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) webSocketClient.subscribe("list", this::handleListEvent);
            else webSocketClient.unsubscribe("list");
        });

        subscribeIngredients.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if(newVal) webSocketClient.subscribe("ingredients", json -> triggerRefresh());
            else webSocketClient.unsubscribe("ingredients");
        });

        subscribePrepSteps.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if(newVal) webSocketClient.subscribe("steps", json -> triggerRefresh());
            else webSocketClient.unsubscribe("steps");

        });

    }

    private void setupLanguageSwitch(ResourceBundle resourceBundle) {
        System.out.println("Debug current language is: "+currentLocale.getLanguage());
        //getting the flag icons for the menu
        switch (currentLocale.getLanguage()) {
            case "nl" -> language.setGraphic(getFlagIcon("/client/images/nl_flag.png"));
            case "ro" -> language.setGraphic(getFlagIcon("/client/images/ro_flag.png"));
            case "es" -> language.setGraphic(getFlagIcon("/client/images/es_flag.png"));
            case "de" -> language.setGraphic(getFlagIcon("/client/images/de_flag.png"));
            default -> language.setGraphic(getFlagIcon("/client/images/uk_flag.png"));
        }
        language.setText("");
        MenuItem english=new MenuItem("", getFlagIcon("/client/images/uk_flag.png"));
        MenuItem dutch=new MenuItem("", getFlagIcon("/client/images/nl_flag.png"));
        MenuItem romanian=new MenuItem("", getFlagIcon("/client/images/ro_flag.png"));
        MenuItem spanish=new MenuItem("", getFlagIcon("/client/images/es_flag.png"));
        MenuItem german=new MenuItem("", getFlagIcon("/client/images/de_flag.png"));

        english.setOnAction(e -> {
            Locale locale=new Locale("en");
            Locale.setDefault(locale);
            configService.setAppLanguage("en");
            currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            Locale.setDefault(locale);
            language.setGraphic(getFlagIcon("/client/images/uk_flag.png"));
        });
        dutch.setOnAction(e ->{
            Locale locale=new Locale("nl");
            Locale.setDefault(locale);
           configService.setAppLanguage("nl");
           currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/nl_flag.png"));
        });
        romanian.setOnAction(e -> {
            Locale locale=new Locale("ro");
            Locale.setDefault(locale);
            configService.setAppLanguage("ro");
            currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/ro_flag.png"));
        });
        german.setOnAction(e -> {
            Locale locale = new Locale("de");
            Locale.setDefault(locale);
            configService.setAppLanguage("de");
            currentLocale = locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/de_flag.png"));
        });
        spanish.setOnAction(e -> {
            Locale locale = new Locale("es");
            Locale.setDefault(locale);
            configService.setAppLanguage("es");
            currentLocale = locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/es_flag.png"));
        });

        language.getItems().setAll(english, dutch, romanian, german, spanish);
    }

    //helper to load images
    private ImageView getFlagIcon(String path){
        try{
            ImageView imageView=new ImageView(new Image(getClass().getResourceAsStream(path)));
            imageView.setFitHeight(20);
            imageView.setFitWidth(20);
            return imageView;
        } catch (Exception e) {
            System.out.println("Could not load flag icon: "+ path);
            return null;
        }
    }

    private void filterListener(){
        ClientConfig cfg=configService.getConfig();

        if(filterEnglish!=null){
            filterEnglish.setSelected(cfg.isShowEnglish());
        }
        if(filterDutch!=null){
            filterDutch.setSelected(cfg.isShowDutch());
        }
        if(filterRomanian!=null){
            filterRomanian.setSelected(cfg.isShowRomanian());
        }
        if(filterGerman!=null){
            filterGerman.setSelected(cfg.isShowGerman());
        }
        if(filterSpanish!=null){
            filterSpanish.setSelected(cfg.isShowSpanish());
        }
        if(filterEnglish!=null)
            filterEnglish.selectedProperty().addListener(
                    (obs, oldName, newName) ->{
                        configService.setShowEnglish(newName);
                        applyFilter();
                    });
        if(filterDutch!=null)
            filterDutch.selectedProperty().addListener(
                    (obs, oldName, newName) -> {
                        configService.setShowDutch(newName);
                        applyFilter();
                    });
        if(filterRomanian!=null)
            filterRomanian.selectedProperty().addListener(
                    (obs, oldName, newName) -> {
                        configService.setShowRomanian(newName);
                        applyFilter();
                    });
        if(filterGerman!=null)
            filterGerman.selectedProperty().addListener(
                    (obs, oldName, newName)->{
                        configService.setShowGerman(newName);
                        applyFilter();
                    }
            );
        if(filterSpanish!=null)
            filterSpanish.selectedProperty().addListener(
                    (obs, oldName, newName)->{
                        configService.setShowSpanish(newName);
                        applyFilter();
                    }
            );
    }

    public void applyFilter() {

        if (filterBreakfast == null ||
                filterLunch == null ||
                filterDinner == null ||
                filterSnack == null) {
            return;
        }

        recipeList.getItems().clear();

        // Languages
        List<String> selectedLanguages = new ArrayList<>();
        if (filterEnglish.isSelected()) selectedLanguages.add("en");
        if (filterDutch.isSelected()) selectedLanguages.add("nl");
        if (filterRomanian.isSelected()) selectedLanguages.add("ro");
        if (filterGerman.isSelected()) selectedLanguages.add("de");
        if (filterSpanish.isSelected()) selectedLanguages.add("es");

        //updating the language filter button based on the selection
        if(languageFilter!=null)
        {
            String noneText="None";
            String allText="All languages";

            //it shouldnt be able to be null from initialize
            if(resourceBundle!=null){
                if(resourceBundle.containsKey("label.none")){
                    noneText=resourceBundle.getString("label.none");
                }
                if(resourceBundle.containsKey("label.all_languages")){
                    allText=resourceBundle.getString("label.all_languages");
                }
            }
            if(selectedLanguages.isEmpty()){
                languageFilter.setText(noneText);
            }else if(selectedLanguages.size()==5){
                languageFilter.setText(allText);
            } else{
                List<String> displayLanguages =new ArrayList<>();
                for(String lang: selectedLanguages){
                    if(lang.equals("English") && resourceBundle!=null && resourceBundle.containsKey("language.english"))
                        displayLanguages.add(resourceBundle.getString("language.english"));
                    else if(lang.equals("Dutch") && resourceBundle!=null && resourceBundle.containsKey("language.dutch"))
                        displayLanguages.add(resourceBundle.getString("language.dutch"));
                    else if(lang.equals("Romanian") && resourceBundle!=null && resourceBundle.containsKey("language.romanian"))
                        displayLanguages.add(resourceBundle.getString("language.romanian"));
                    else if(lang.equals("German") && resourceBundle!=null && resourceBundle.containsKey("language.german"))
                        displayLanguages.add(resourceBundle.getString("language.german"));
                    else if(lang.equals("Spanish") && resourceBundle!=null && resourceBundle.containsKey("language.spanish"))
                        displayLanguages.add(resourceBundle.getString("language.spanish"));
                    else
                        displayLanguages.add(lang);
                }
                languageFilter.setText(String.join(", ", displayLanguages));
            }
        }
        // Meal types
        List<Recipe.MealType> selectedTypes = new ArrayList<>();
        if (filterBreakfast.isSelected()) selectedTypes.add(Recipe.MealType.BREAKFAST);
        if (filterLunch.isSelected()) selectedTypes.add(Recipe.MealType.LUNCH);
        if (filterDinner.isSelected()) selectedTypes.add(Recipe.MealType.DINNER);
        if (filterSnack.isSelected()) selectedTypes.add(Recipe.MealType.SNACK);

        if (mealTypeFilter != null) {
            List<String> selectedMealNames = new ArrayList<>();
            if (filterBreakfast.isSelected()) selectedMealNames.add(resourceBundle.getString("meal.breakfast"));
            if (filterLunch.isSelected()) selectedMealNames.add(resourceBundle.getString("meal.lunch"));
            if (filterDinner.isSelected()) selectedMealNames.add(resourceBundle.getString("meal.dinner"));
            if (filterSnack.isSelected()) selectedMealNames.add(resourceBundle.getString("meal.snack"));

            String allText = resourceBundle.containsKey("meal.any") ? resourceBundle.getString("meal.any") : "All";
            String noneText = resourceBundle.containsKey("label.none") ? resourceBundle.getString("label.none") : "None";

            if (selectedMealNames.isEmpty()) {
                mealTypeFilter.setText(noneText);
            } else if (selectedMealNames.size() == 4) {
                mealTypeFilter.setText(allText);
            } else {
                mealTypeFilter.setText(String.join(", ", selectedMealNames));
            }
        }

        for (Recipe recipe : recipeMap.values()) {

            String lg = recipe.getLanguage();
            if (lg == null) lg = "English";

            Recipe.MealType type = recipe.getMealType();
            if (type == null) type = Recipe.MealType.ANY;

            if (!selectedLanguages.contains(lg)) continue;
            if (type != Recipe.MealType.ANY && !selectedTypes.contains(type)) {
                continue;
            }
            if (showFavoritesOnly && !recipe.isFavorite()) continue;

            recipeList.getItems().add(recipe);
        }
    }

    @FXML
    public void clickRefresh() {
        Recipe previouslySelected = getSelectedRecipe();
        long selectedId = (previouslySelected == null) ? -1 : previouslySelected.getId();
        //get the list of recipes from the server
        ArrayList<Recipe> retrievedRecipeList = server.getAllRecipesFromDatabase();
        recipeMap.clear();
        recipeList.getItems().clear();

        for (Recipe recipe : retrievedRecipeList) {
            // This now works with id instead of name
            if (configService.getConfig().isFavorite(recipe.getId())) {
                recipe.setFavorite(true);
            } else {
                recipe.setFavorite(false);
            }

            recipeMap.put(recipe.getTitle(), recipe);
        }

        applyFilter();

        if (selectedId != -1) {
            for (Recipe r : recipeList.getItems()) {
                if (r.getId() == selectedId) {
                    recipeList.getSelectionModel().select(r);
                    return;
                }
            }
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
        Recipe updated = editUpdateRecipeCtrl.editRecipe(selectedRecipe, resourceBundle);
        // Click refresh should do
        if (updated != null) {
            clickRefresh();
        }
    }

    @FXML
    private void clickAddRecipe() {

        Recipe r = addDelRecipeCtrl.addRecipeDetails(resourceBundle);
        if (r != null) {
            recipeMap.put(r.getTitle(), r);
            if (r.isFavorite()) {
                configService.addFavorite(r.getId()); // persists
            }
        }
        clickRefresh();

    }


    @FXML
    private void clickDeleteRecipe() {
        Recipe selectedRecipe = getSelectedRecipe();
        if (selectedRecipe == null) {
            System.out.println("No recipe selected.");
            return;
        }

        boolean ok = addDelRecipeCtrl.confirmDeleteRecipe(selectedRecipe, resourceBundle);
        if(!ok) return;

        try {
            boolean wasFavorite = configService.getConfig().isFavorite(selectedRecipe.getId());
            locallyDeletedRecipeIds.add(selectedRecipe.getId());
            Recipe deleted = server.deleteRecipe(selectedRecipe.getId());
            recipeMap.remove(selectedRecipe.getTitle());
            recipeList.getItems().remove(selectedRecipe);

            // Notify user if it was a favorite
            if (wasFavorite) {
                configService.removeFavorite(selectedRecipe.getId()); // persists
                selectedRecipe.setFavorite(false); // UI only
            }

            if (!recipeList.getItems().isEmpty()) {
                recipeList.getSelectionModel().select(0);
            } else {
                showRecipe(null);
            }
        } catch (Exception e) {
            locallyDeletedRecipeIds.remove(selectedRecipe.getId());
            e.printStackTrace();
            String title="Error";
            String msg="Failed to delete recipe: ";
            if(resourceBundle!=null){
                if(resourceBundle.containsKey("title.error"))
                    title=resourceBundle.getString("title.error");
                if(resourceBundle.containsKey("alert.failed_delete_recipe"))
                    msg=resourceBundle.getString("alert.failed_delete_recipe");
            }
            showAlert(title, msg+ e.getMessage());
        }
    }



    @FXML
    private void clickDeleteAllRecipes() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        String title = "Delete All Recipes";
        String header = "Are you sure?";
        String content = "This will permanently delete all recipes!";

        if (resourceBundle != null) {
            if (resourceBundle.containsKey("title.delete_all_recipes"))
                title = resourceBundle.getString("title.delete_all_recipes");
            if (resourceBundle.containsKey("header.delete_all_confirm"))
                header = resourceBundle.getString("header.delete_all_confirm");
            if (resourceBundle.containsKey("content.delete_all_warning"))
                content = resourceBundle.getString("content.delete_all_warning");
        }

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        try {
            // mark my current favorites as "deleted by me" so websocket won't show mourning
            locallyDeletedRecipeIds.addAll(configService.getConfig().getFavoriteRecipeIds());

            // delete on server
            server.deleteAllRecipes();
            configService.clearFavorites();

            // clear UI
            recipeMap.clear();
            recipeList.getItems().clear();
            showRecipe(null);

            // normal confirmation (NOT mourning)
            String okTitle = "Deleted";
            String okMsg = "All recipes have been deleted.";

            if (resourceBundle != null) {
                if (resourceBundle.containsKey("title.deleted"))
                    okTitle = resourceBundle.getString("title.deleted");
                if (resourceBundle.containsKey("alert.all_recipes_deleted"))
                    okMsg = resourceBundle.getString("alert.all_recipes_deleted");
            }

            showAlert(okTitle, okMsg);

        } catch (Exception e) {
            e.printStackTrace();

            String errTitle = "Error";
            String errMsg = "Failed to delete recipes: ";

            if (resourceBundle != null) {
                if (resourceBundle.containsKey("title.error"))
                    errTitle = resourceBundle.getString("title.error");
                if (resourceBundle.containsKey("alert.failed_delete_all"))
                    errMsg = resourceBundle.getString("alert.failed_delete_all");
            }

            showAlert(errTitle, errMsg + e.getMessage());
        }
    }




    @FXML
    private void clickShoppingList() {
        primaryCtrl.showShoppingList();
    }

    @FXML
    private void clickAddIngredient() {
        Recipe selectedRecipe = getSelectedRecipe();
        if (selectedRecipe == null) return;

        RecipeIngredient ri = addDelIngredientCtrl.addIngredient(this.resourceBundle);
        if (ri == null) return;

        selectedRecipe.getIngredients().add(ri);
        refreshIngredientDisplay(selectedRecipe);
        editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe, resourceBundle);
    }


    @FXML
    private void clickDeleteIngredient() {
        Recipe selectedRecipe = getSelectedRecipe();
        if (selectedRecipe == null) {
            return;
        }
        RecipeIngredient ingredient=getSelectedIngredient();
        if (ingredient != null) {
            selectedRecipe.removeIngredient(ingredient);
            refreshIngredientDisplay(selectedRecipe);
            editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe, resourceBundle);
        }
    }
    @FXML
    private void clickEditIngredient() {
        Recipe selectedRecipe = getSelectedRecipe();
        RecipeIngredient ingredient = getSelectedIngredient();

        if (selectedRecipe == null || ingredient == null) return;

        if (addDelIngredientCtrl.editIngredient(ingredient, this.resourceBundle)) {
            refreshIngredientDisplay(selectedRecipe);
            editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe, resourceBundle);
        }
    }

    @FXML
    private void clickAddPreparation() {
        Recipe selected = getSelectedRecipe();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/addPreparationStep.fxml"));
            loader.setResources(this.resourceBundle);

            if (injector != null) {
                loader.setControllerFactory(injector::getInstance);
            } else {
                loader.setControllerFactory(type -> new AddPreparationStepCtrl(server));
            }

            Parent root = loader.load();

            AddPreparationStepCtrl ctrl = loader.getController();
            ctrl.setMyRecipesCtrl(this);
            ctrl.setRecipe(selected);
            ctrl.setResourceBundle(this.resourceBundle);

            Stage stage = new Stage();
            stage.setTitle(resourceBundle.getString("title.add_prep_step"));
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickDeletePreparation(){
        // since the list view has a string object instead of prep steps
        // i am going to use the index
        int indexSeleced=preparationList.getSelectionModel().getSelectedIndex();
        Recipe selectedRecipe=getSelectedRecipe();
        if(selectedRecipe==null){
            return;
        }
        if(indexSeleced<0){
            showAlert(resourceBundle.getString("title.no_selection"), resourceBundle.getString("alert.select_step_delete"));
            return;
        }
        List<PreparationStep> steps= selectedRecipe.getSteps();
        //added this to check that the UI is in sync
        if(indexSeleced>= steps.size()){
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.list_out_of_sync"));
            return;
        }
        PreparationStep stepDelete=steps.get(indexSeleced);
        Alert alert=new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(resourceBundle.getString("title.delete_step"));
        alert.setHeaderText(resourceBundle.getString("header.delete_step"));
        alert.setContentText(resourceBundle.getString("content.delete_confirmation")+ " "
                + stepDelete.getDescription()+"?");
        Optional<ButtonType> result=alert.showAndWait();
        if(result.isPresent() && result.get()==ButtonType.OK){
            try{
                server.deletePreparationStep(stepDelete.getId());
                selectedRecipe.getSteps().remove(indexSeleced);
                showRecipe(selectedRecipe);
            }catch (Exception e){
                e.printStackTrace();
                showAlert(resourceBundle.getString("title.error"),
                        resourceBundle.getString("alert.fail_del_step")+
                                " "+ e.getMessage());
            }
        }
    }

    @FXML
    private void clickEditPreparation() {
        int selectedIndex = preparationList.getSelectionModel().getSelectedIndex();
        Recipe selectedRecipe = getSelectedRecipe();

        if (selectedRecipe == null || selectedIndex < 0) {
            showAlert(resourceBundle.getString("title.no_selection"), resourceBundle.getString("alert.select_step_to_edit"));
            return;
        }
        if (selectedIndex >= selectedRecipe.getSteps().size()) {
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.list_out_of_sync"));
            return;
        }

        PreparationStep preparationStep = selectedRecipe.getSteps().get(selectedIndex);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/editPreparationStep.fxml"));
            loader.setResources(this.resourceBundle);

            if (injector != null) {
                loader.setControllerFactory(injector::getInstance);
            } else {
                loader.setControllerFactory(type -> new EditStepCtrl(server));
            }

            Parent root = loader.load();

            EditStepCtrl ctrl = loader.getController();
            ctrl.setRecipesCtrl(this);
            ctrl.setRecipe(selectedRecipe);
            ctrl.setStepEdit(preparationStep);
            ctrl.setResourceBundle(this.resourceBundle);

            Stage stage = new Stage();
            String title = "Edit Preparation Step";
            if (this.resourceBundle != null && this.resourceBundle.containsKey("button.edit_preparation"))
                title = this.resourceBundle.getString("button.edit_preparation");

            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void clickToggleFavorite() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert(resourceBundle.getString("title.no_recipe_selected"),
                    resourceBundle.getString("alert.select_recipe"));
            return;
        }
        boolean isNowFav = configService.toggleFavorite(selected.getId());
        selected.setFavorite(isNowFav);
        favButton.setText(isNowFav ? "★" : "☆");
        recipeList.refresh();
    }




    private Recipe getSelectedRecipe() {
        // I believe with only this it should work
        return recipeList.getSelectionModel().getSelectedItem();
    }
    private RecipeIngredient getSelectedIngredient()
    {
        return ingredientList.getSelectionModel().getSelectedItem();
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

    @FXML
    public void clickClearFavourites() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(resourceBundle.getString("title.delete_favs"));
        alert.setHeaderText(null);
        alert.setContentText(resourceBundle.getString("content.delete_favs_confirm"));
        ButtonType buttonTypeYes = new ButtonType(resourceBundle.getString("button.yes"));
        ButtonType buttonTypeNo = new ButtonType(resourceBundle.getString("button.no"));
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == buttonTypeYes) {
            configService.clearFavorites();
            recipeList.getItems().clear();
            System.out.println("Favourites cleared.");
        }
    }

    public void showRecipe(Recipe recipe) {
        recipeName.setText("");
        ingredientList.getItems().clear();
        preparationList.getItems().clear();

        if (recipe == null) {
            favButton.setText("☆");
            return;
        }

        recipeName.setText(recipe.getTitle());
        servingsField.setText(String.valueOf(recipe.getServings()));
        scaleField.clear();
        recipe.setScaleFactor(1.0);
        favButton.setText(recipe.isFavorite() ? "★" : "☆");

        if (recipe.getIngredients() != null) {
            ingredientList.getItems().addAll(recipe.getIngredients());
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
        String cloneText = "Clone";
        String downloadText = "Download";
        String deleteAllText = "Delete All Recipes";

        if (resourceBundle != null) {
            if (resourceBundle.containsKey("menu.clone"))
                cloneText = resourceBundle.getString("menu.clone");
            if (resourceBundle.containsKey("menu.download"))
                downloadText = resourceBundle.getString("menu.download");
            if (resourceBundle.containsKey("menu.delete_all"))
                deleteAllText = resourceBundle.getString("menu.delete_all");
        }

        recipeOptionsMenu = new ContextMenu();

        MenuItem clone = new MenuItem(cloneText);
        MenuItem download = new MenuItem(downloadText);

        MenuItem deleteAll = new MenuItem(deleteAllText);
        deleteAll.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        deleteAll.setOnAction(e -> clickDeleteAllRecipes());

        clone.setOnAction(e -> clickClone());
        download.setOnAction(e -> clickDownLoad());

        recipeOptionsMenu.getItems().addAll(
                clone,
                download,
                new SeparatorMenuItem(),
                deleteAll
        );

        optionsButton.setOnMouseClicked(e ->
                recipeOptionsMenu.show(optionsButton, Side.BOTTOM, 0, 0)
        );
    }

    private void clickDownLoad(){
        Recipe currentRecipe = getSelectedRecipe();
        if (currentRecipe == null) {
            showAlert(resourceBundle.getString("title.fail"),
                    resourceBundle.getString("title.no_recipe_selected"));
            return;
        }
        try {
            boolean success = currentRecipe.saveToDownloads();
            if(success){
                showAlert("Download complete", "Recipe saved to Downloads folder.");
            } else {
                showAlert("Download failed", "Could not save recipe. Check file permissions.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Download error", "An error occurred: " + e.getMessage());
        }
    }


    /**
     * Clones a recipe whilst asking the user for the cloned recipes name as outlined in the backlog
     */
    private void clickClone() {
        Recipe currentRecipe = getSelectedRecipe();
        if (currentRecipe == null) {
            System.out.println("Cannot clone null recipe");
            return;
        }
        String suffix=" (copy)";
        /*if(resourceBundle!=null && resourceBundle.containsKey("suffix.copy"))
            suffix= resourceBundle.getString("suffix.copy");*/
        //i changed my mind i think it s better to just save it as copy
        // since that s the international version of the name, if someone disagrees they can uncomment
        //suffix.copy is put in the language files just in case

        TextInputDialog dialog = new TextInputDialog(currentRecipe.getTitle() + suffix);
        dialog.setTitle(resourceBundle.getString("title.clone_recipe"));
        dialog.setHeaderText(resourceBundle.getString("header.enter_name"));
        dialog.setContentText(resourceBundle.getString("content.clone_name"));

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        String newTitle = result.get().trim();
        if (newTitle.isEmpty()) {
            showAlert(resourceBundle.getString("title.invalid_name"),
                    resourceBundle.getString("alert.non_empty_name"));
            return;
        }

        if (recipeMap.containsKey(newTitle)) {
            showAlert(resourceBundle.getString("title.already_used"), resourceBundle.getString("alert.choose_different_name"));
            return;
        }

        try {
            var client = ClientBuilder.newClient();
            Recipe clonedRecipe = client.target(server.apiUrl("/api/recipe/clone/" + currentRecipe.getId()))
                    .queryParam("newTitle", newTitle)
                    .request(MediaType.APPLICATION_JSON)
                    .post(null, Recipe.class);

            if (clonedRecipe != null) {
                recipeMap.put(clonedRecipe.getTitle(), clonedRecipe);
                clickRefresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(resourceBundle.getString("title.error"),
                    resourceBundle.getString("alert.failed_clone")+" " + e.getMessage());
        }
    }


    @FXML
    private void openRecipeOptions() {
        recipeOptionsMenu.getItems().removeIf(item -> "Clear Favourites".equals(item.getText()));

        if (showFavoritesOnly) {
            recipeOptionsMenu.getItems().add(new SeparatorMenuItem());

            MenuItem clear = new MenuItem(resourceBundle.getString("menu.clear_favourites"));
            clear.setStyle("-fx-text-fill: red; -fx-font-weight: bold;"); // Red text to prevent mistakes
            clear.setOnAction(e -> clickClearFavourites());

            recipeOptionsMenu.getItems().add(clear);
        }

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
            var target = client.target(server.apiUrl("/api/search/recipes"))
                    .queryParam("q", text);

            List<Recipe> found = target
                    .request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Recipe>>() {});

            recipeMap.clear();
            recipeList.getItems().clear();
            if (!found.isEmpty()) {
                for (Recipe recipe : found) {
                    // Works with id now
                    if (configService.getConfig().isFavorite(recipe.getId())) {
                        recipe.setFavorite(true);
                    } else {
                        recipe.setFavorite(false);
                    }
                    recipeMap.put(recipe.getTitle(), recipe);
                }
            }
            applyFilter();
            recipeList.requestFocus();
        } catch (Exception e) {
            System.out.println("Search request failed");
            e.printStackTrace();

            // Basic alert system
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(resourceBundle.getString("title.connection_error"));
            alert.setHeaderText(resourceBundle.getString("header.could_not_search"));
            alert.setContentText(resourceBundle.getString("content.unable_connect_server"));
            alert.showAndWait();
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RecipeToShopping.fxml"));
            loader.setResources(this.resourceBundle);

            if (injector != null) {
                loader.setControllerFactory(injector::getInstance);
            }

            Parent root = loader.load();
            RecipeToShoppingOverviewCtrl ctrl = loader.getController();

            ctrl.setRecipe(recipeThis);
            ctrl.setShoppingListCtrl(primaryCtrl.getShoppingListCtrl());
            ctrl.setAddDelIngredientCtrl(addDelIngredientCtrl);

            Stage popupStage = new Stage();
            String popupTitle = java.text.MessageFormat.format(
                    resourceBundle.getString("title.shopping_popup"),
                    recipeThis.getTitle()
            );
            popupStage.setTitle(popupTitle);
            popupStage.setScene(new Scene(root));
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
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
        if (recipe != null && recipe.getIngredients() != null) {
            ingredientList.getItems().addAll(recipe.getIngredients());
        }
    }

    @FXML
    public void clickApplyScale() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert(resourceBundle.getString("title.no_recipe_selected"), resourceBundle.getString("alert.select_recipe"));
            return;
        }

        double factor;
        try {
            String scaleText = scaleField.getText().trim();
            factor = scaleText.isEmpty() ? 1.0 : Double.parseDouble(scaleText);
        } catch (NumberFormatException e) {
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.scale_factor_num"));
            return;
        }

        String scaleText = scaleField.getText().trim();
        boolean scaleWasEntered = !scaleText.isEmpty();

        if (scaleWasEntered) {
            try {
                factor = Double.parseDouble(scaleText);
            } catch (NumberFormatException e) {
                showAlert(resourceBundle.getString("title.error"),
                        resourceBundle.getString("alert.scale_factor_num"));
                return;
            }
        }

        int servings;
        try {
            servings = Integer.parseInt(servingsField.getText().trim());
            if (servings <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.servings_positive"));
            return;
        }

        boolean servingsChanged = selected.getServings() != servings;
        selected.setServings(servings);

        selected.setScaleFactor(factor);

        if(servingsChanged) {
            editUpdateRecipeCtrl.UpdateRecipe(selected, resourceBundle);
        }

        NutritionalValue perServing = selected.getScaledNutritionalValue();
        double servingSize = selected.getScaledServingSizeGrams();
        double kcal100 = selected.getKcalPer100gEstimate();

        String title = resourceBundle.getString("title.scaling_info");
        String format = resourceBundle.getString("format.scaling_info");
        if (scaleWasEntered) {
            showAlert(title, String.format(format,
                            factor,
                            servings,
                            servingSize,
                            kcal100,
                            perServing.getKcal(),
                            perServing.getFat(),
                            perServing.getProtein(),
                            perServing.getCarbohydrates()
                    )
            );
        }
        ingredientList.refresh();
    }

    @FXML
    private void clickResetScale() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert(resourceBundle.getString("title.no_recipe_selected"), resourceBundle.getString("alert.select_recipe"));
            return;
        }

        selected.resetScaling();
        scaleField.clear();
        showAlert(resourceBundle.getString("title.reset_alert"), resourceBundle.getString("alert.scaling_reset"));
        ingredientList.refresh();
    }

    /**
     * Helper method for normalizing units
     * @param ing Gets an ingredient line that has its unit and value
     * @return returns an ingredient line with its normalized value if normalization applies
     */
    private String normalizeUnitDisplay(RecipeIngredient ing) {
        if (ing == null) return "";

        double value = ing.getAmount();
        Unit unit = ing.getUnit();

        Recipe r = getSelectedRecipe();
        double scale = (r== null) ? 1.0 : r.getScaleFactor();
        if (unit != null) {
            value *= scale;
        }
        String name = ing.getIngredientName();
        switch (unit) {
            case Gram -> {
                if (value >= 1000)
                    return String.format("%.2f kg %s", value / 1000, name);
                return String.format("%.2f g %s", value, name);
            }
            case Kilogram -> {
                if (value < 1)
                    return String.format("%.2f g %s", value * 1000, name);
                return String.format("%.2f kg %s", value, name);
            }
            case Milliliter -> {
                if (value >= 1000)
                    return String.format("%.2f l %s", value / 1000, name);
                return String.format("%.2f ml %s", value, name);
            }
            case Liter -> {
                if (value < 1)
                    return String.format("%.2f ml %s", value * 1000, name);
                return String.format("%.2f l %s", value, name);
            }
            default -> {
                return formatAmount(value) + " " + unit.getDisplayUnit(value) + " " + name;
            }
        }
    }

    private String formatAmount(double value) {
        double rounded = Math.round(value * 100.0) / 100.0;

        // format with 2 decimals, then trim
        String s = Double.toString(rounded);

        // remove trailing zeros: 2.00 becomes 2, 2.50 becomes 2.5
        while(s.contains(".") && s.endsWith("0")) {
            s = s.substring(0, s.length() -1);
        }
        if (s.endsWith(".")) {
            s = s.substring(0, s.length() -1);
        }

        // fix for -0
        if (s.equals("-0")) {
            s = "0";
        }

        return s;
    }

    @FXML
    public void clickShowNutritionInfo() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert(resourceBundle.getString("title.no_recipe_selected"), resourceBundle.getString("alert.select_recipe"));
            return;
        }

        double factor;
        try {
            String scaleText = scaleField.getText().trim();
            factor = scaleText.isEmpty() ? 1.0 : Double.parseDouble(scaleText);
            if (factor <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.scale_factor"));
            return;
        }

        int servings;
        try {
            String s = servingsField.getText().trim();
            servings = s.isEmpty() ? selected.getServings() : Integer.parseInt(s);
            if (servings <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(resourceBundle.getString("title.error"), resourceBundle.getString("alert.servings_positive_num"));
            return;
        }

        selected.setScaleFactor(factor);
        selected.setServings(servings);

        NutritionalValue perServing = selected.getScaledNutritionalValue();
        double servingSize = selected.getScaledServingSizeGrams();
        double kcal100 = selected.getKcalPer100gEstimate();

        String title = resourceBundle.getString("title.nutrition_info");
        String format = resourceBundle.getString("format.nutrition_info");

        showAlert(
                title,
                String.format(
                        format,
                        factor,
                        servings,
                        servingSize,
                        kcal100,
                        perServing.getKcal(),
                        perServing.getFat(),
                        perServing.getProtein(),
                        perServing.getCarbohydrates()
                )
        );
    }

    private void handleWebSocketMessage(String message) {
        System.out.println("Processing WebSocket: " + message);

        // If message is about recipes, refresh
        if (message.contains("ADD:") || message.contains("UPDATE:") ||
                message.contains("DELETE:") || message.contains("RECIPE")) {
            Platform.runLater(this::clickRefresh);
        }
    }

    private void triggerRefresh() {
        System.out.println("WebSocket update received - refreshing everything");
        Platform.runLater(this::clickRefresh);
    }

    private void handleListEvent(JsonObject payload) {
        if (payload == null) {
            triggerRefresh();
            return;
        }

        if (payload.has("type")) {
            String type = payload.get("type").getAsString();

            if ("recipes_deleted".equals(type) && payload.has("data") && payload.get("data").isJsonArray()) {
                JsonArray arr = payload.getAsJsonArray("data");

                for (int i = 0; i < arr.size(); i++) {
                    JsonObject obj = arr.get(i).getAsJsonObject();
                    long id = obj.get("id").getAsLong();
                    String title = obj.has("title") ? obj.get("title").getAsString() : ("#" + id);

                    if (configService.getConfig().isFavorite(id)) {
                        // remove favorite locally (persist!)
                        configService.removeFavorite(id);

                        // warn ONLY if not deleted by me
                        boolean deletedByMe = locallyDeletedRecipeIds.remove(id);
                        if (!deletedByMe) {
                            String t = resourceBundle.getString("title.favorite_deleted");
                            String msg = java.text.MessageFormat.format(
                                    resourceBundle.getString("alert.favorite_deleted_by_other"),
                                    title
                            );
                            showAlert(t, msg);
                        }
                    }
                }
            }
        }

        // always refresh UI
        triggerRefresh();
    }




}
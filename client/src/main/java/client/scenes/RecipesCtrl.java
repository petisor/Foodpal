package client.scenes;

import client.utils.ClientConfig;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import client.utils.WebSocketClient;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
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
import com.deepl.api.Translator;
import com.deepl.api.TextResult;
import javafx.application.Platform;





public class RecipesCtrl implements Initializable {

    private final PrimaryCtrl primaryCtrl; // For navigation
    private final ServerUtils server;
    private final Add_Del_RecipeCtrl addDelRecipeCtrl;
    private final Add_Del_IngredientCtrl addDelIngredientCtrl;
    private final Edit_Update_RecipeCtrl editUpdateRecipeCtrl;
    private final Map<String, Recipe> recipeMap = new HashMap<>();
    private final ConfigService configService;
    private Translator translator;
    private final Map<String, String> translationCache = new HashMap<>();
    private WebSocketClient webSocketClient;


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

    //buttons for subscribing to websocket service
    @FXML
    private MenuButton subscribeMenu;
    @FXML
    private CheckBox subscribeRecipe;
    @FXML
    private CheckBox subscribeIngredients;
    @FXML
    private CheckBox subscribePrepSteps;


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
                       ConfigService configService) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.addDelRecipeCtrl = addDelRecipeCtrl;
        this.editUpdateRecipeCtrl = editUpdateRecipeCtrl;
        this.addDelIngredientCtrl= addDelIngredientCtrl;
        this.configService = configService;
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
                    String displayName = translateTitle(item.getTitle(), currentLocale);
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
                    showAlert("Server error", "could not load recipes");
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
        setupSubscriptionDropdown();
        filterListener();
        setupRecipeOptionsMenu(resourceBundle);
        setupLanguageSwitch(resourceBundle);
        //set up the websocket client
        String wsUrl = "ws://localhost:8080/ws";
        webSocketClient = new WebSocketClient(wsUrl);

        webSocketClient.subscribe("ingredients", json -> triggerRefresh());
        System.out.println("WebSocket with all subscriptions enabled");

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


    }
    private void setupSubscriptionDropdown() {
        if (subscribeMenu == null) return;
        String recipesLabel="Recipes";
        String ingredientsLabel="Ingredients";
        String prepLabel="Preparation Steps";
        // Create checkboxes if not injected from FXML
        if (subscribeRecipe == null) {
            if(this.resourceBundle!=null && resourceBundle.containsKey("checkbox.recipes"))
                recipesLabel=this.resourceBundle.getString("checkbox.recipes");
            if(this.resourceBundle!=null && this.resourceBundle.containsKey("checkbox.ingredients"))
                ingredientsLabel=this.resourceBundle.getString("checkbox.ingredients");
            if(this.resourceBundle!=null && this.resourceBundle.containsKey("checkbox.prep_steps"))
                prepLabel=this.resourceBundle.getString("checkbox.ingredients");
        }
        subscribeRecipe=new CheckBox(recipesLabel);
        subscribeIngredients=new CheckBox(ingredientsLabel);
        subscribePrepSteps=new CheckBox(prepLabel);
        // Set up listeners for subscribe/unsubscribe
        subscribeRecipe.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if(newVal) webSocketClient.subscribe("list", json -> triggerRefresh());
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

        // Create container for checkboxes
        VBox container = new VBox(6, subscribeRecipe, subscribeIngredients, subscribePrepSteps);
        container.setStyle("-fx-padding: 10;");

        CustomMenuItem customItem = new CustomMenuItem(container);
        customItem.setHideOnClick(false);
        subscribeMenu.getItems().add(customItem);
    }

    private void setupLanguageSwitch(ResourceBundle resourceBundle) {
        System.out.println("Debug current language is: "+currentLocale.getLanguage());
        //getting the flag icons for the menu
      if(currentLocale.getLanguage().equals("nl")){
            language.setGraphic(getFlagIcon("/client/images/nl_flag.png"));
        } else if(currentLocale.getLanguage().equals("ro")){
            language.setGraphic(getFlagIcon("/client/images/ro_flag.png"));
        }else {
            language.setGraphic(getFlagIcon("/client/images/uk_flag.png"));
        }
        language.setText("");
        MenuItem english=new MenuItem("", getFlagIcon("/client/images/uk_flag.png"));
        MenuItem dutch=new MenuItem("", getFlagIcon("/client/images/nl_flag.png"));
        MenuItem romanian=new MenuItem("", getFlagIcon("/client/images/ro_flag.png"));

        english.setOnAction(e -> {
            Locale locale=new Locale("en");
            configService.setAppLanguage("en");
            currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/uk_flag.png"));
        });
        dutch.setOnAction(e ->{
            Locale locale=new Locale("nl");
           configService.setAppLanguage("nl");
           currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/nl_flag.png"));
        });
        romanian.setOnAction(e -> {
            Locale locale=new Locale("ro");
            configService.setAppLanguage("ro");
            currentLocale=locale;
            primaryCtrl.changeLanguage(locale);
            language.setGraphic(getFlagIcon("/client/images/ro_flag.png"));
        });

        language.getItems().setAll(english, dutch, romanian);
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
        if (filterEnglish != null && filterEnglish.isSelected()) selectedLanguages.add("English");
        if (filterDutch != null && filterDutch.isSelected()) selectedLanguages.add("Dutch");
        if (filterRomanian != null && filterRomanian.isSelected()) selectedLanguages.add("Romanian");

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
            }else if(selectedLanguages.size()==3){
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
        Recipe updated = editUpdateRecipeCtrl.editRecipe(selectedRecipe);
        // Click refresh should do
        if (updated != null) {
            clickRefresh();
        }
    }

    @FXML
    private void clickAddRecipe() {
        Recipe r = addDelRecipeCtrl.addRecipeDetails();
        if(r!=null) {
            recipeMap.put(r.getTitle(), r);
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
        if(selectedRecipe.isFavorite()==true)
        {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("can't delete favourite");
            alert.setHeaderText(null);
            alert.setContentText("this recipe is favourited!");
            alert.showAndWait();
        }
        else {

            boolean ok = addDelRecipeCtrl.confirmDeleteRecipe(selectedRecipe);

            if (ok && selectedRecipe.isFavorite() == false) {
                recipeMap.remove(selectedRecipe.getTitle());
                int index = recipeList.getItems().indexOf(selectedRecipe);
                recipeList.getItems().remove(selectedRecipe);
                if (!recipeList.getItems().isEmpty()) {
                    int newindex = Math.max(0, index - 1);
                    recipeList.getSelectionModel().select(newindex);
                } else {
                    showRecipe(null);
                }
            }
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
        editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe);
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
            editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe);
        }
    }
    @FXML
    private void clickEditIngredient() {
        Recipe selectedRecipe = getSelectedRecipe();
        RecipeIngredient ingredient = getSelectedIngredient();

        if (selectedRecipe == null || ingredient == null) return;

        if (addDelIngredientCtrl.editIngredient(ingredient, this.resourceBundle)) {
            refreshIngredientDisplay(selectedRecipe);
            editUpdateRecipeCtrl.UpdateRecipe(selectedRecipe);
        }
    }

    @FXML
    private void clickAddPreparation() {
        Recipe selected=getSelectedRecipe();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/addPreparationStep.fxml"));
            loader.setResources(this.resourceBundle);
            loader.setControllerFactory(type -> new AddPreparationStepCtrl(server));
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
        alert.setContentText("content.delete_confirmation"+ " "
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
    private void clickEditPreparation(){
        int selectedIndex=preparationList.getSelectionModel().getSelectedIndex();
        Recipe selectedRecipe=getSelectedRecipe();
        if(selectedRecipe==null || selectedIndex<0){
            showAlert(resourceBundle.getString("title.no_selection"), "Please select a step to edit");
            return;
        }
        if(selectedIndex>=selectedRecipe.getSteps().size()){
            showAlert(resourceBundle.getString("title.error"), "List not in sync. Please refresh.");
            return;
        }
        PreparationStep preparationStep=selectedRecipe.getSteps().get(selectedIndex);
        try{
            FXMLLoader loader=new FXMLLoader(getClass().getResource("/client/scenes/editPreparationStep.fxml"), this.resourceBundle);
            loader.setResources(this.resourceBundle);
            loader.setControllerFactory(type -> new EditStepCtrl(server));
            Parent root=loader.load();

            EditStepCtrl ctrl=loader.getController();
            ctrl.setRecipesCtrl(this);
            ctrl.setRecipe(selectedRecipe);
            ctrl.setStepEdit(preparationStep);
            Stage stage=new Stage();
            String title="Edit Preparation Step";
            if(this.resourceBundle!=null && this.resourceBundle.containsKey("button.edit_preparation"))
                title=this.resourceBundle.getString("button.edit_preparation");
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void clickToggleFavorite() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) return;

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
        alert.setTitle("Delete Favourites");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete your favourites?");
        ButtonType buttonTypeYes = new ButtonType("Yes");
        ButtonType buttonTypeNo = new ButtonType("No");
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
        //default english text in case the bundle doesn't work
        String cloneText= "Clone";
        String downloadText="Download";

        if(resourceBundle!=null){
            cloneText=resourceBundle.getString("menu.clone");
            downloadText=resourceBundle.getString("menu.download");
        }

        MenuItem clone = new MenuItem(cloneText);
        MenuItem download = new MenuItem(downloadText);

        clone.setOnAction(e -> clickClone());
        download.setOnAction(e -> clickDownLoad());

        recipeOptionsMenu = new ContextMenu(clone, download);
    }

    private void clickDownLoad(){
        Recipe currentRecipe = getSelectedRecipe();
        if (currentRecipe == null) {
            System.out.println("Cannot download null recipe");
            return;
        }
        currentRecipe.saveToDownloads();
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

        TextInputDialog dialog = new TextInputDialog(currentRecipe.getTitle() + " (copy)");
        dialog.setTitle("Clone Recipe");
        dialog.setHeaderText("Enter a name for the cloned recipe:");
        dialog.setContentText("Name:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        String newTitle = result.get().trim();
        if (newTitle.isEmpty()) {
            showAlert("Invalid name", "Please enter a non-empty name.");
            return;
        }

        if (recipeMap.containsKey(newTitle)) {
            showAlert("Name already used", "Please choose a different name.");
            return;
        }

        try {
            var client = ClientBuilder.newClient();
            Recipe clonedRecipe = client.target("http://localhost:8080/api/recipe/clone/" + currentRecipe.getId())
                    .queryParam("newTitle", newTitle)
                    .request(MediaType.APPLICATION_JSON)
                    .post(null, Recipe.class);

            if (clonedRecipe != null) {
                recipeMap.put(clonedRecipe.getTitle(), clonedRecipe);
                clickRefresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to clone recipe: " + e.getMessage());
        }
    }


    @FXML
    private void openRecipeOptions() {
        if (recipeOptionsMenu.getItems().size() > 3) {
            recipeOptionsMenu.getItems().subList(3, recipeOptionsMenu.getItems().size()).clear();
        }
        if (showFavoritesOnly) {
            recipeOptionsMenu.getItems().add(new SeparatorMenuItem());

            MenuItem clear = new MenuItem("Clear Favourites");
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
            var target = client.target("http://localhost:8080/api/search/recipes")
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
        Recipe recipeThis = getSelectedRecipe();
        if (recipeThis == null) {
            System.out.println("No recipe selected.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("RecipeToShopping.fxml")
            );
            loader.setResources(this.resourceBundle);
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
                translator=new Translator("896ce36f-3671-4891-b615-c1f16494872f:fx");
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
        if (recipe != null && recipe.getIngredients() != null) {
            ingredientList.getItems().addAll(recipe.getIngredients());
        }
    }

    @FXML
    public void clickApplyScale() {
        Recipe selected = getSelectedRecipe();
        if (selected == null) {
            showAlert("No recipe selected", "Please select a recipe first.");
            return;
        }

        double factor;
        try {
            String scaleText = scaleField.getText().trim();
            factor = scaleText.isEmpty() ? 1.0 : Double.parseDouble(scaleText);
        } catch (NumberFormatException e) {
            showAlert("Error", " Scale factor must be a number.");
            return;
        }

        int servings;
        try {
            servings = Integer.parseInt(servingsField.getText().trim());
            if (servings <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            showAlert("Error", "Servings must be a positive whole number.");
            return;
        }

        boolean servingsChanged = selected.getServings() != servings;
        selected.setServings(servings);

        selected.setScaleFactor(factor);

        if(servingsChanged) {
            editUpdateRecipeCtrl.UpdateRecipe(selected);
        }

        NutritionalValue perServing = selected.getScaledNutritionalValue();
        double servingSize = selected.getScaledServingSizeGrams();
        double kcal100 = selected.getKcalPer100gEstimate();

        showAlert(
            "Scaling info",
                String.format(
                        "Scale factor: x%.2f\nServings: %d\nServing size (est): %.1fg\nKcal/100g (est): %.1f\n\nPer serving: " +
                                "%.1f kcal, %.1f fat, %.1f protein, %.1f carbs",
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
        ingredientList.refresh();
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
        showAlert("Reset", "Scaling has been reset to 1.0");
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
            showAlert("No recipe selected", "Please select a recipe first.");
            return;
        }

        double factor;
        try {
            String scaleText = scaleField.getText().trim();
            factor = scaleText.isEmpty() ? 1.0 : Double.parseDouble(scaleText);
            if (factor <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Error", "Scale factor must be a positive number");
            return;
        }

        int servings;
        try {
            String s = servingsField.getText().trim();
            servings = s.isEmpty() ? selected.getServings() : Integer.parseInt(s);
            if (servings <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Error", "Servings must be a positive whole number");
            return;
        }

        selected.setScaleFactor(factor);
        selected.setServings(servings);

        NutritionalValue perServing = selected.getScaledNutritionalValue();
        double servingSize = selected.getScaledServingSizeGrams();
        double kcal100 = selected.getKcalPer100gEstimate();

        showAlert(
            "Nutrition info",
                String.format(
                        "Scale factor: x%.2f\nServings: %d\nServing size (est): %.1fg\nKcal/100g (est):" +
                                " %.2f\n\nPer serving: %.1f kcal, %.1f g fat, %.1f g protein, %.1f g carbs",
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



}
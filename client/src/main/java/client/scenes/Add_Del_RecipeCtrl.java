package client.scenes;

import commons.*;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.Map;
import java.util.HashMap;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import com.google.inject.Inject;


import java.util.Optional;
import java.util.ResourceBundle;

public class Add_Del_RecipeCtrl {
    /**
     * adds a recipe, creates a dialog where user fills in data
     * it checks if the title already exists in the provided list
     * if it s a unique title, then it calls a post function
     */

    private final ServerUtils server;
    private final ConfigService configService;

    @Inject
    public Add_Del_RecipeCtrl(ServerUtils server, ConfigService configService) {
        this.server = server;
        this.configService = configService;
    }

    public Recipe addRecipeDetails(ResourceBundle resourceBundle) {
        String currentTitle = "";
        String currentLang = "en";
        Recipe.MealType currentMeal = Recipe.MealType.ANY;
        boolean currentFav = false;

        while (true) {
            Dialog<Recipe> dialog = new Dialog<>();
            String titleText = "Create New Recipe";
            String favText = "Favourite?";
            String mealPrompt = "Select meal type";
            String langPrompt = "Select language";
            String titlePrompt = "Title";
            String labelLang = "Language: ";
            String labelMeal = "Meal Type: ";
            String btnApply = "Apply";
            String btnCancel = "Cancel";

            if (resourceBundle != null) {
                if(resourceBundle.containsKey("title.create_recipe")) titleText = resourceBundle.getString("title.create_recipe");
                if(resourceBundle.containsKey("checkbox.favourite")) favText = resourceBundle.getString("checkbox.favourite");
                if(resourceBundle.containsKey("prompt.select_meal_type")) mealPrompt = resourceBundle.getString("prompt.select_meal_type");
                if(resourceBundle.containsKey("prompt.select_language")) langPrompt = resourceBundle.getString("prompt.select_language");
                if(resourceBundle.containsKey("prompt.title")) titlePrompt = resourceBundle.getString("prompt.title");
                if(resourceBundle.containsKey("label.language_colon")) labelLang = resourceBundle.getString("label.language_colon");
                if(resourceBundle.containsKey("label.meal_type_colon")) labelMeal = resourceBundle.getString("label.meal_type_colon");
                if(resourceBundle.containsKey("button.apply")) btnApply = resourceBundle.getString("button.apply");
                if(resourceBundle.containsKey("button.cancel")) btnCancel = resourceBundle.getString("button.cancel");
            }
            dialog.setTitle(titleText);
            ButtonType applyBtnType = new ButtonType(btnApply, ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelBtnType = new ButtonType(btnCancel, ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(applyBtnType, cancelBtnType);

            TextField titleField = new TextField(currentTitle);
            titleField.setPromptText(titlePrompt);

            CheckBox favouriteField = new CheckBox(favText);
            favouriteField.setSelected(currentFav);

            // Translated language ComboBox
            ComboBox<String> languageField = new ComboBox<>();
            languageField.setPromptText(langPrompt);

            String[] langCodes = {"en", "nl", "ro", "de", "es"};

            Map<String, String> labelToCode = new HashMap<>();
            Map<String, String> codeToLabel = new HashMap<>();

            for (String code : langCodes) {
                String key = "language." + switch (code) {
                    case "en" -> "english";
                    case "nl" -> "dutch";
                    case "ro" -> "romanian";
                    case "de" -> "german";
                    case "es" -> "spanish";
                    default -> code;
                };

                String label = resourceBundle != null && resourceBundle.containsKey(key)
                        ? resourceBundle.getString(key)
                        : code;

                labelToCode.put(label, code);
                codeToLabel.put(code, label);
                languageField.getItems().add(label);
            }

            languageField.setValue(codeToLabel.getOrDefault(currentLang, "English"));

            ComboBox<String> mealTypeField = new ComboBox<>();
            mealTypeField.setPromptText(mealPrompt);

            for (Recipe.MealType type : Recipe.MealType.values()) {
                String key = "meal." + type.name().toLowerCase(); // meal.any, meal.breakfast, ...
                String label;
                if (resourceBundle != null && resourceBundle.containsKey(key)) {
                    label = resourceBundle.getString(key);
                } else {
                    label = type.name(); // fallback
                }
                mealTypeField.getItems().add(label);
            }

            String currentMealKey = "meal." + currentMeal.name().toLowerCase();
            String currentMealLabel = resourceBundle != null && resourceBundle.containsKey(currentMealKey)
                    ? resourceBundle.getString(currentMealKey)
                    : currentMeal.name();
            mealTypeField.setValue(currentMealLabel);

            VBox box = new VBox(10);
            box.setPadding(new Insets(10));
            box.getChildren().addAll(titleField, favouriteField, new Label(labelLang), languageField, new Label(labelMeal), mealTypeField);
            dialog.getDialogPane().setContent(box);

            dialog.setResultConverter(button -> {
                if (button == applyBtnType) {
                    Recipe r = new Recipe(titleField.getText().trim());
                    String selectedlangLabel = languageField.getValue();
                    r.setLanguage(labelToCode.get(selectedlangLabel));

                    String selectedLabel = mealTypeField.getValue();
                    for (Recipe.MealType type : Recipe.MealType.values()) {
                        String key = "meal." + type.name().toLowerCase();
                        String label = resourceBundle != null && resourceBundle.containsKey(key)
                                ? resourceBundle.getString(key)
                                : type.name();
                        if (label.equals(selectedLabel)) {
                            r.setMealType(type);
                            break;
                        }
                    }

                    return r;
                }
                return null;
            });

            Optional<Recipe> result = dialog.showAndWait();

            if (result.isEmpty()) {
                return null;
            }

            Recipe newRecipe = result.get();

            currentTitle = newRecipe.getTitle();
            currentLang = newRecipe.getLanguage();
            currentMeal = newRecipe.getMealType();
            currentFav = newRecipe.isFavorite();

            if (newRecipe.getTitle().isEmpty()) {
                showAlert("Error", "Title cannot be empty.");
                continue;
            }

            try {
                var client = ClientBuilder.newClient();
                Response response = client.target(server.apiUrl("/api/recipe/"))
                        .request(MediaType.APPLICATION_JSON)
                        .post(Entity.entity(newRecipe, MediaType.APPLICATION_JSON));

                if (response.getStatus() == 200) {
                    Recipe saved = response.readEntity(Recipe.class);
                    if (favouriteField.isSelected()) {
                        configService.addFavorite(saved.getId());
                        saved.setFavorite(true); // UI only
                    }


                    String successTitle = "Success";
                    String successMsg = "Recipe saved: ";

                    if (resourceBundle != null) {
                        if (resourceBundle.containsKey("title.success"))
                            successTitle = resourceBundle.getString("title.success");
                        if (resourceBundle.containsKey("alert.recipe_saved_add"))
                            successMsg = resourceBundle.getString("alert.recipe_saved_add");
                    }

                    showAlert(successTitle, successMsg + saved.getTitle());
                    return saved;

                } else if (response.getStatus() == 409) {
                    showAlert("Error", "A recipe with this title already exists.");
                    continue;

                } else {
                    showAlert("Fail", "Server error: " + response.getStatus());
                }
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    @FXML
    public void deleteRecipe(Recipe recipe) {
        if (recipe == null) return;

        var client = ClientBuilder.newClient();
        Response response = client.target(server.apiUrl("/api/recipe/" + recipe.getId()))
                .request()
                .delete();

        if (response.getStatus() == 200 || response.getStatus() == 204) {
            System.out.println("Recipe deleted successfully: " + recipe.getTitle());
        } else {
            Platform.runLater(() ->
                    showAlert("Fail", "Recipe failed to delete: " + response.getStatus())
            );
        }
    }


    public boolean confirmDeleteRecipe(Recipe recipe, ResourceBundle resourceBundle) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        String title="Delete Recipe";
        String header="Are you sure you want to delete this recipe?";
        if(resourceBundle!=null){
            if(resourceBundle.containsKey("title.delete_recipe"))
                title= resourceBundle.getString("title.delete_recipe");
            if(resourceBundle.containsKey("alert.sure_delete_recipe"))
                header=resourceBundle.getString("alert.sure_delete_recipe");
        }
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(recipe.getTitle());

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }


    /**
     * makes a new recipe based on the selected one
     * @param original the recipe that is being cloned
     * @return Returns a new recipe with a name that has been selected by the user.
     */
    public Recipe cloneRecipe(Recipe original, ResourceBundle resourceBundle) {
        if (original == null) return null;
        return cloneRecipe(original, original.getTitle() + " (copy)", resourceBundle);
    }

    public Recipe cloneRecipe(Recipe original, String newTitle, ResourceBundle resourceBundle) {
        if (original == null) return null;

        Recipe cloned = new Recipe(newTitle);

        cloned.setFavorite(original.isFavorite());
        cloned.setLanguage(original.getLanguage());

        if (original.getIngredients() != null) {
            for (RecipeIngredient ri : original.getIngredients()) {
                if (ri == null || ri.getIngredient() == null) continue;

                Ingredient ing = ri.getIngredient();
                NutritionalValue nv = ing.getNutritionalValue();

                NutritionalValue nvCopy = nv == null ? null :
                        new NutritionalValue(nv.getFat(), nv.getProtein(), nv.getCarbohydrates());

                Ingredient ingredientCopy = new Ingredient(ing.getName(), nvCopy);

                cloned.addIngredient(
                    ingredientCopy,
                    ri.getAmount(),
                    ri.getUnit()
                );

            }
        }

        if (original.getSteps() != null) {
            for (PreparationStep step : original.getSteps()) {
                if (step == null) continue;

                PreparationStep copy = new PreparationStep(step.getDescription());
                copy.setRecipe(cloned);
                cloned.getSteps().add(copy);
            }
        }

        sendPost(cloned, resourceBundle);
        return cloned;
    }
    /**
     * sends a post with the recipe to the target url, where it will get stored in the database
     *
     * @param recipe the recipe that will be sent to the endpoint
     */
    public void sendPost(Recipe recipe, ResourceBundle resourceBundle) {
        var client = ClientBuilder.newClient();
        var response = client.target(server.apiUrl("/api/recipe/"))
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(recipe, MediaType.APPLICATION_JSON));

        Platform.runLater(() -> {
            String titleSuccess = "Success";
            String msgSuccess = "Recipe saved: ";
            String titleFail = "Fail";
            String msgFail = "Recipe failed: ";

            if (resourceBundle != null) {
                if (resourceBundle.containsKey("title.success"))
                    titleSuccess = resourceBundle.getString("title.success");
                if (resourceBundle.containsKey("alert.recipe_saved_add"))
                    msgSuccess = resourceBundle.getString("alert.recipe_saved_add");
                if (resourceBundle.containsKey("title.fail"))
                    titleFail = resourceBundle.getString("title.fail");
                if (resourceBundle.containsKey("alert.recipe_failed_add"))
                    msgFail = resourceBundle.getString("alert.recipe_failed_add");
            }

            if (response.getStatus() == 200) {
                Recipe saved = response.readEntity(Recipe.class);
                showAlert(titleSuccess, msgSuccess + saved.getTitle());
            } else if (response.getStatus() == 409) {
                showAlert("Error", "A recipe with this title already exists.");
            } else {
                showAlert(titleFail, msgFail + response.getStatus());
            }
        });
    }

    /**
     * sends an alert to the user, telling if the post was successful
     *
     * @param status  if the post was successful or not
     * @param message the message of the return status
     */
    public void showAlert(String status, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(status);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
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

import java.util.Optional;
import java.util.ResourceBundle;

public class Add_Del_RecipeCtrl {
    /**
     * adds a recipe, creates a dialog where user fills in data
     * it checks if the title already exists in the provided list
     * if it s a unique title, then it calls a post function
     */
    public Recipe addRecipeDetails(ResourceBundle resourceBundle) {
        //variables in case user has to try again bcs of duplicate
        String currentTitle = "";
        String currentLang = "English";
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
            // Set up buttons
            ButtonType applyBtnType = new ButtonType(btnApply, ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelBtnType = new ButtonType(btnCancel, ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(applyBtnType, cancelBtnType);

            // Inputs - initialized with 'current' variables to persist data across loop iterations
            TextField titleField = new TextField(currentTitle);
            titleField.setPromptText(titlePrompt);

            CheckBox favouriteField = new CheckBox(favText);
            favouriteField.setSelected(currentFav);

            ComboBox<String> languageField = new ComboBox<>();
            languageField.getItems().addAll("English", "Dutch", "Romanian", "German", "Spanish");
            languageField.setPromptText(langPrompt);
            languageField.setValue(currentLang);

            ComboBox<Recipe.MealType> mealTypeField = new ComboBox<>();
            mealTypeField.getItems().addAll(Recipe.MealType.values());
            mealTypeField.setPromptText(mealPrompt);
            mealTypeField.setValue(currentMeal);

            VBox box = new VBox(10);
            box.setPadding(new Insets(10));
            box.getChildren().addAll(titleField, favouriteField, new Label(labelLang), languageField, new Label(labelMeal), mealTypeField);
            dialog.getDialogPane().setContent(box);

            // Result Converter
            dialog.setResultConverter(button -> {
                if (button == applyBtnType) {
                    Recipe r = new Recipe(titleField.getText().trim());
                    r.setLanguage(languageField.getValue());
                    r.setFavorite(favouriteField.isSelected());
                    r.setMealType(mealTypeField.getValue());
                    return r;
                }
                return null;
            });

            Optional<Recipe> result = dialog.showAndWait();

            if (result.isEmpty()) {
                return null;
            }

            Recipe newRecipe = result.get();

            // Update state vars in case we loop back
            currentTitle = newRecipe.getTitle();
            currentLang = newRecipe.getLanguage();
            currentMeal = newRecipe.getMealType();
            currentFav = newRecipe.isFavorite();

            // 2. Client-side Validation
            if (newRecipe.getTitle().isEmpty()) {
                showAlert("Error", "Title cannot be empty.");
                continue; // Loop again
            }

            // 3. Server-side Check (Try to POST)
            try {
                var client = ClientBuilder.newClient();
                Response response = client.target("http://localhost:8080/api/recipe/")
                        .request(MediaType.APPLICATION_JSON)
                        .post(Entity.entity(newRecipe, MediaType.APPLICATION_JSON));

                if (response.getStatus() == 200) {
                    Recipe saved = response.readEntity(Recipe.class);

                    String successTitle = "Success";
                    String successMsg = "Recipe saved: ";
                    if(resourceBundle != null && resourceBundle.containsKey("title.success"))
                        successTitle = resourceBundle.getString("title.success");
                    if(resourceBundle != null && resourceBundle.containsKey("alert.recipe_saved_add"))
                        successMsg = resourceBundle.getString("alert.recipe_saved_add");

                    showAlert(successTitle, successMsg + saved.getTitle());
                    return saved; // returns valid recipe

                } else if (response.getStatus() == 409) {
                    // duplicate
                    String errTitle = "Name already used";
                    String errMsg = "Please choose a different name.";
                    if(resourceBundle != null && resourceBundle.containsKey("title.already_used"))
                        errTitle = resourceBundle.getString("title.already_used");
                    if(resourceBundle != null && resourceBundle.containsKey("alert.choose_different_name"))
                        errMsg = resourceBundle.getString("alert.choose_different_name");

                    showAlert(errTitle, errMsg);
                    // continue loop -> Dialog reopens with previous data

                } else {
                    // Other Error
                    showAlert("Fail", "Server returned error: " + response.getStatus());
                }
            } catch (Exception e) {
                e.printStackTrace();
                return null; // exit
            }
        }
    }

    @FXML
    public void deleteRecipe(Recipe recipe) {
        if (recipe == null) return;

        var client = ClientBuilder.newClient();
        var response = client.target("http://localhost:8080/api/recipe/" + recipe.getId())
                .request()
                .delete();

        Platform.runLater(() -> {
            if (response.getStatus() == 200 || response.getStatus() == 204) {
                showAlert("Success", "Recipe deleted: " + recipe.getTitle());
            } else {
                showAlert("Fail", "Recipe failed to delete: " + response.getStatus());
            }
        });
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
        System.out.println(recipe);
        var client = ClientBuilder.newClient();
        var response = client.target("http://localhost:8080/api/recipe/")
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
                    } else {
                        showAlert(titleFail, msgFail + response.getStatus());
                    }
                }
        );

        Platform.runLater(() -> {
            if (response.getStatus() == 200) {
                Recipe saved = response.readEntity(Recipe.class);
                showAlert("Success", "Recipe saved: " + saved.getTitle());
            } else if (response.getStatus() == 409) { // Conflict = duplicate title
                showAlert("Error", "A recipe with this title already exists: " + recipe.getTitle());
            } else {
                showAlert("Fail", "Recipe failed: " + response.getStatus());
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
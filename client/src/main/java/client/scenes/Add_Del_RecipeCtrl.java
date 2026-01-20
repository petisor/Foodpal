package client.scenes;

import commons.*;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.ResourceBundle;

public class Add_Del_RecipeCtrl {
    @FXML
    /**
     * adds a recipe, creates a dialog where user fills in data,then calls a post function
     */
    public Recipe addRecipeDetails(ResourceBundle resourceBundle) {
        Dialog<Recipe> dialog = new Dialog<>();
        // default strings in case bundle is null
        String titleText = "Create New Recipe";
        String favText = "Favourite?";
        String mealPrompt = "Select meal type";
        String langPrompt = "Select language";
        String titlePrompt = "Title";
        String labelLang = "Language: ";
        String labelMeal = "Meal Type: ";
        if (resourceBundle != null) {
            if(resourceBundle.containsKey("title.create_recipe")) titleText = resourceBundle.getString("title.create_recipe");
            if(resourceBundle.containsKey("checkbox.favourite")) favText = resourceBundle.getString("checkbox.favourite");
            if(resourceBundle.containsKey("prompt.select_meal_type")) mealPrompt = resourceBundle.getString("prompt.select_meal_type");
            if(resourceBundle.containsKey("prompt.select_language")) langPrompt = resourceBundle.getString("prompt.select_language");
            if(resourceBundle.containsKey("prompt.title")) titlePrompt = resourceBundle.getString("prompt.title");
            if(resourceBundle.containsKey("label.language_colon")) labelLang = resourceBundle.getString("label.language_colon");
            if(resourceBundle.containsKey("label.meal_type_colon")) labelMeal = resourceBundle.getString("label.meal_type_colon");
        }

        dialog.setTitle(titleText);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField();
        CheckBox favouriteField = new CheckBox(favText);
        // selecting the language
        ComboBox<String> languageField=new ComboBox<>();

        ComboBox<Recipe.MealType> mealTypeField = new ComboBox<>();
        mealTypeField.getItems().addAll(Recipe.MealType.values());
        mealTypeField.setPromptText(mealPrompt);
        mealTypeField.getSelectionModel().select(Recipe.MealType.ANY);

        languageField.getItems().addAll("English", "Dutch", "Romanian", "German", "Spanish");
        languageField.setPromptText(langPrompt);
        languageField.getSelectionModel().select("English"); //this is the default

        titleField.setPromptText(titlePrompt);

        VBox box = new VBox(10);
        box.setPadding(new Insets(10, 10, 10, 10));
        box.getChildren().addAll(titleField, favouriteField, new Label(labelLang), languageField, new Label(labelMeal), mealTypeField);
        dialog.getDialogPane().setContent(box);


        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Recipe r=new Recipe(titleField.getText());
                r.setLanguage(languageField.getValue());
                r.setFavorite(favouriteField.isSelected());
                r.setMealType(mealTypeField.getValue());
                return r;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(recipe -> sendPost(recipe, resourceBundle));
        Recipe recipe = dialog.getResult();
        return recipe;
    }

    @FXML
    public void deleteRecipe(Recipe recipe, ResourceBundle resourceBundle) {
        //when the delete request was sent it returnd a 200 status with no body
        // and it caused saved.getTitle to throw a NullPointer exception so i changed it
        var client = ClientBuilder.newClient();
        // I think this was the wrong url, so I changed it
        var response = client.target("http://localhost:8080/api/recipe/" + recipe.getId() + "/delete")
                .request()
                .delete();
        Platform.runLater(() -> {
                    String titleSuccess = "Success";
                    String msgSuccess = "Recipe deleted: ";
                    String titleFail = "Fail";
                    String msgFail = "Recipe failed to delete: ";
                    if (resourceBundle != null) {
                        if (resourceBundle.containsKey("title.success")) titleSuccess = resourceBundle.getString("title.success");
                        if (resourceBundle.containsKey("alert.recipe_deleted")) msgSuccess = resourceBundle.getString("alert.recipe_deleted");
                        if (resourceBundle.containsKey("title.fail")) titleFail = resourceBundle.getString("title.fail");
                        if (resourceBundle.containsKey("alert.recipe_delete_failed")) msgFail = resourceBundle.getString("alert.recipe_delete_failed");
                    }
                    if (response.getStatus() == 200) {
                        showAlert(titleSuccess, msgSuccess + recipe.getTitle());
                    } else {
                        showAlert(titleFail, msgFail + response.getStatus());
                    }
                }
        );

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

        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteRecipe(recipe, resourceBundle);
            return true;
        }
        return false;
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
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
import java.util.Set;

public class Add_Del_RecipeCtrl {
    /**
     * adds a recipe, creates a dialog where user fills in data,then calls a post function
     */
    @FXML
    public Recipe addRecipeDetails(Set<String> existingTitles) {
        Recipe resultRecipe = null;

        while (true) {
            Dialog<Recipe> dialog = new Dialog<>();
            dialog.setTitle("Create New Recipe");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField titleField = new TextField();
            CheckBox favouriteField = new CheckBox("Favourite?");
            ComboBox<String> languageField = new ComboBox<>();
            ComboBox<Recipe.MealType> mealTypeField = new ComboBox<>();

            // Meal type setup
            mealTypeField.getItems().addAll(Recipe.MealType.values());
            mealTypeField.setPromptText("Select meal type");
            mealTypeField.getSelectionModel().select(Recipe.MealType.ANY);

            // Language setup
            languageField.getItems().addAll("English", "Dutch", "Romanian");
            languageField.setPromptText("Select language");
            languageField.getSelectionModel().select("English");

            titleField.setPromptText("Title");

            VBox box = new VBox(10);
            box.setPadding(new Insets(10));
            box.getChildren().addAll(
                    new Label("Title:"), titleField,
                    favouriteField,
                    new Label("Language:"), languageField,
                    new Label("Meal Type:"), mealTypeField
            );
            dialog.getDialogPane().setContent(box);

            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {
                    Recipe r = new Recipe(titleField.getText().trim());
                    r.setLanguage(languageField.getValue());
                    r.setFavorite(favouriteField.isSelected());
                    r.setMealType(mealTypeField.getValue());
                    return r;
                }
                return null;
            });

            Optional<Recipe> optionalRecipe = dialog.showAndWait();

            if (optionalRecipe.isEmpty()) {
                break;
            }

            Recipe newRecipe = optionalRecipe.get();

            // Check for duplicate locally
            boolean exists = existingTitles.stream()
                    .anyMatch(t -> t.equalsIgnoreCase(newRecipe.getTitle()));

            if (exists) {
                showAlert("Error", "A recipe with this title already exists. Please choose a different title.");
                continue;
            }

            // If unique, send to server
            sendPost(newRecipe);
            resultRecipe = newRecipe;
            break;
        }

        return resultRecipe;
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

    public boolean confirmDeleteRecipe(Recipe recipe) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Recipe");
        alert.setHeaderText("Are you sure you want to delete this recipe?");
        alert.setContentText(recipe.getTitle());

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }


    /**
     * makes a new recipe based on the selected one
     * @param original the recipe that is being cloned
     * @return Returns a new recipe with a name that has been selected by the user.
     */
    public Recipe cloneRecipe(Recipe original) {
        if (original == null) return null;
        return cloneRecipe(original, original.getTitle() + " (copy)");
    }

    public Recipe cloneRecipe(Recipe original, String newTitle) {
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

        sendPost(cloned);
        return cloned;
    }
    /**
     * sends a post with the recipe to the target url, where it will get stored in the database
     *
     * @param recipe the recipe that will be sent to the endpoint
     */
    public void sendPost(Recipe recipe) {
        System.out.println(recipe);
        var client = ClientBuilder.newClient();
        var response = client.target("http://localhost:8080/api/recipe/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(recipe, MediaType.APPLICATION_JSON));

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
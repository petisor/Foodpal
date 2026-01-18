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

public class Add_Del_RecipeCtrl {
    @FXML
    /**
     * adds a recipe, creates a dialog where user fills in data,then calls a post function
     */
    public Recipe addRecipeDetails() {
        Dialog<Recipe> dialog = new Dialog<>();
        dialog.setTitle("Create New Recipe");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField();
        TextArea descField = new TextArea();
        CheckBox favouriteField = new CheckBox("Favourite?");
        TextField createdByField = new TextField();
        // selecting the language
        ComboBox<String> languageField=new ComboBox<>();
        languageField.getItems().addAll("English", "Dutch", "Romanian");
        languageField.setPromptText("Select language");
        languageField.getSelectionModel().select("English"); //this is the default

        titleField.setPromptText("Title");
        descField.setPromptText("Description");
        createdByField.setPromptText("Your name");

        VBox box = new VBox(10);
        box.setPadding(new Insets(10, 10, 10, 10));
        box.getChildren().addAll(titleField, descField, favouriteField, createdByField, new Label("Language: "), languageField);
        dialog.getDialogPane().setContent(box);


        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Recipe r=new Recipe(
                        titleField.getText(),
                        descField.getText(),
                        createdByField.getText()
                );
                r.setLanguage(languageField.getValue());
                r.setFavorite(favouriteField.isSelected());
                return r;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(recipe -> sendPost(recipe));
        Recipe recipe = dialog.getResult();
        return recipe;
    }

    @FXML
    public void deleteRecipe(long recipe_id) {
        var client = ClientBuilder.newClient();
        // I think this was the wrong url, so I changed it
        var response = client.target("http://localhost:8080/api/recipe/" + recipe_id + "/delete")
                .request()
                .delete();
        Platform.runLater(() -> {
                    if (response.getStatus() == 200) {
                        Recipe saved = response.readEntity(Recipe.class);
                        showAlert("Succes", "Recipe deleted: " + saved.getTitle());
                    } else {
                        showAlert("Fail", "Recipe failed to delete: " + response.getStatus());
                    }
                }
        );

    }

    public boolean confirmDeleteRecipe(Recipe recipe) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Recipe");
        alert.setHeaderText("Are you sure you want to delete this recipe?");
        alert.setContentText(recipe.getTitle());

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteRecipe(recipe.getId());
            return true;
        }
        return false;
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

        Recipe cloned = new Recipe(
                newTitle,
                original.getDescription(),
                original.getCreatedBy()
        );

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
                        showAlert("Succes", "Recipe saved: " + saved.getTitle());
                    } else {
                        showAlert("Fail", "Recipe failed: " + response.getStatus());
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
package client.scenes;

import commons.Recipe;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;


public class Edit_Update_RecipeCtrl {
    public Recipe editRecipe(Recipe recipe) {
        if (recipe == null) return null;

        Dialog<Recipe> dialog = new Dialog<>();
        dialog.setTitle("Edit Recipe");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField(recipe.getTitle());
        CheckBox favouriteField = new CheckBox("Favourite?");
        favouriteField.setSelected(recipe.isFavorite());

        ComboBox<String> languageField = new ComboBox<>();
        languageField.getItems().addAll("English", "Dutch", "Romanian");
        languageField.setValue(recipe.getLanguage());

        ComboBox<Recipe.MealType> mealTypeField = new ComboBox<>();
        mealTypeField.getItems().addAll(Recipe.MealType.values());
        mealTypeField.setValue(recipe.getMealType());

        titleField.setPromptText("Title");
        languageField.setPromptText("Select language");
        mealTypeField.setPromptText("Select meal type");

        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.getChildren().addAll(
                titleField,
                favouriteField,
                new Label("Language:"),
                languageField,
                new Label("Meal Type:"),
                mealTypeField
        );

        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                recipe.setTitle(titleField.getText());
                recipe.setFavorite(favouriteField.isSelected());
                recipe.setLanguage(languageField.getValue());
                recipe.setMealType(mealTypeField.getValue());
                return recipe;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(this::UpdateRecipe);
        return dialog.getResult();
    }


    public void UpdateRecipe(Recipe recipe) {
        try {
            var client = ClientBuilder.newClient();
            var response = client.target("http://localhost:8080/api/recipe/edit")
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(recipe, MediaType.APPLICATION_JSON));
            Platform.runLater(() -> {
                        if (response.getStatus() == 200) {
                            Recipe saved = response.readEntity(Recipe.class);
                            alert("Succes", "Recipe saved: " + saved.getTitle());
                        } else {
                            alert("Fail", "Recipe failed: " + response.getStatus());
                        }
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void alert(String status, String mes) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(status);
        alert.setHeaderText(null);
        alert.setContentText(mes);
        alert.showAndWait();
    }
}

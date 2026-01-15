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
        Dialog<Recipe> dialog = new Dialog<>();
        dialog.setTitle("Edit Recipe");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField();
        TextArea descField = new TextArea();
        CheckBox favouriteField = new CheckBox("Favourite(Y/N)");
        TextField createdByField = new TextField();
        ComboBox<String> languageField=new ComboBox<>();
        languageField.getItems().addAll("English", "Dutch", "Romanian");
        languageField.setPromptText("Select language");
        languageField.getSelectionModel().select(recipe.getLanguage());

        titleField.setText(recipe.getTitle());
        descField.setText(recipe.getDescription());
        favouriteField.setSelected(recipe.isFavorite());
        createdByField.setText(recipe.getCreatedBy());


        titleField.setPromptText("Title");
        descField.setPromptText("Description");
        createdByField.setPromptText("Your name");

        VBox box = new VBox(10);
        box.setPadding(new Insets(10, 10, 10, 10));
        box.getChildren().addAll(titleField, descField, favouriteField, createdByField, new Label("Language: "), languageField);
        dialog.getDialogPane().setContent(box);


        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                if (titleField.getText() != null && !titleField.getText().isEmpty())
                    recipe.setTitle(titleField.getText());
                if (createdByField.getText() != null && !createdByField.getText().isEmpty())
                    recipe.setCreatedBy(createdByField.getText());
                if (descField.getText() != null && !descField.getText().isEmpty())
                    recipe.setDescription(descField.getText());

                recipe.setFavorite(favouriteField.isSelected());
                recipe.setLanguage(languageField.getValue());
                return recipe;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(recipe1 -> UpdateRecipe(recipe1));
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

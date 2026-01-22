package client.scenes;

import commons.Recipe;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import client.utils.ConfigService;
import client.utils.ServerUtils;
import com.google.inject.Inject;


import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;


public class Edit_Update_RecipeCtrl {

    private final ServerUtils server;
    private final ConfigService configService;

    @Inject
    public Edit_Update_RecipeCtrl(ServerUtils server, ConfigService configService) {
        this.server = server;
        this.configService = configService;
    }

    public Recipe editRecipe(Recipe recipe, ResourceBundle resourceBundle) {
        if (recipe == null) return null;

        Dialog<Recipe> dialog = new Dialog<>();
        String titleText = "Edit Recipe";
        String promptTitle = "Title";
        String promptLang = "Select language";
        String promptMeal = "Select meal type";
        String lblFav = "Favourite?";
        String lblLang = "Language:";
        String lblMeal = "Meal Type:";
        if (resourceBundle != null) {
            if (resourceBundle.containsKey("title.edit_recipe")) titleText = resourceBundle.getString("title.edit_recipe");
            if (resourceBundle.containsKey("prompt.title")) promptTitle = resourceBundle.getString("prompt.title");
            if (resourceBundle.containsKey("prompt.select_language")) promptLang = resourceBundle.getString("prompt.select_language");
            if (resourceBundle.containsKey("prompt.select_meal_type")) promptMeal = resourceBundle.getString("prompt.select_meal_type");
            if (resourceBundle.containsKey("checkbox.favourite")) lblFav = resourceBundle.getString("checkbox.favourite");
            if (resourceBundle.containsKey("label.language_colon")) lblLang = resourceBundle.getString("label.language_colon");
            if (resourceBundle.containsKey("label.meal_type_colon")) lblMeal = resourceBundle.getString("label.meal_type_colon");
        }
        dialog.setTitle(titleText);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField(recipe.getTitle());
        CheckBox favouriteField = new CheckBox(lblFav);
        favouriteField.setSelected(configService.getConfig().isFavorite(recipe.getId()));

        ComboBox<String> languageField = new ComboBox<>();
        languageField.setPromptText(promptLang);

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

            String label = (resourceBundle != null && resourceBundle.containsKey(key))
                    ? resourceBundle.getString(key)
                    : code;

            labelToCode.put(label, code);
            codeToLabel.put(code, label);
            languageField.getItems().add(label);
            String current = recipe.getLanguage();
            languageField.setValue(codeToLabel.getOrDefault(current, codeToLabel.get("en")));
        }



        ComboBox<Recipe.MealType> mealTypeField = new ComboBox<>();
        mealTypeField.getItems().addAll(Recipe.MealType.values());
        mealTypeField.setValue(recipe.getMealType());

        titleField.setPromptText(promptTitle);
        languageField.setPromptText(promptLang);
        mealTypeField.setPromptText(promptMeal);

        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.getChildren().addAll(
                titleField,
                favouriteField,
                new Label(lblLang),
                languageField,
                new Label(lblMeal),
                mealTypeField
        );

        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                recipe.setTitle(titleField.getText());
                boolean newFav = favouriteField.isSelected();
                boolean oldFav = configService.getConfig().isFavorite(recipe.getId());

                if (newFav && !oldFav) configService.addFavorite(recipe.getId());
                if (!newFav && oldFav) configService.removeFavorite(recipe.getId());

                recipe.setFavorite(newFav); // UI only;
                String selectedLabel = languageField.getValue();
                recipe.setLanguage(labelToCode.getOrDefault(selectedLabel, "en"));
                recipe.setMealType(mealTypeField.getValue());
                return recipe;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(r -> UpdateRecipe(r, resourceBundle));
        return dialog.getResult();
    }


    public void UpdateRecipe(Recipe recipe, ResourceBundle resourceBundle) {
        try {
            var client = ClientBuilder.newClient();
            var response = client.target(server.apiUrl("/api/recipe/edit"))
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(recipe, MediaType.APPLICATION_JSON));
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
                            alert(titleSuccess, msgSuccess + saved.getTitle());
                        } else {
                            alert(titleFail, msgFail + response.getStatus());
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

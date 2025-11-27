package client;

import commons.Recipe;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class AddRecipeCtrl {
    @FXML
    /**
     * adds a recipe, creates a dialog where user fills in data,then calls a post function
     */
    private void addRecipeDetails() {
        Dialog<Recipe> dialog = new Dialog<>();
        dialog.setTitle("Create New Recipe");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField();
        TextArea descField = new TextArea();
        CheckBox publicField = new CheckBox("Public?");
        TextField createdByField = new TextField();

        titleField.setPromptText("Title");
        descField.setPromptText("Description");
        createdByField.setPromptText("Your name");

        VBox box = new VBox(10);
        box.setPadding(new Insets(10, 10, 10, 10));
        box.getChildren().addAll(titleField, descField, publicField, createdByField);
        dialog.getDialogPane().setContent(box);


        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return new Recipe(
                        titleField.getText(),
                        descField.getText(),
                        publicField.isSelected(),
                        createdByField.getText()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(recipe -> sendPost(recipe));
    }
    /**
     * sends a post with the recipe to the target url, where it will get stored in the database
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
                            showAlert("Succes", "Recipe saved: " + saved.title);
                        } else {
                            showAlert("Fail", "Recipe failed: " + response.getStatus());
                        }
                    }
            );

    }

    /**
     * sends an alert to the user, telling if the post was successful
     * @param status if the post was successful or not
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
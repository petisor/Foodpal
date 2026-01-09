package client.scenes;

import commons.PreparationStep;
import commons.Recipe;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddPreparationStepCtrl {

    @FXML
    private TextField fieldStepString;

    private RecipesCtrl recipesCtrl;

    private Recipe currentRecipe;
    /**
     * Sets the reference to the main controller so we can pass data back.
     */
    public void setMyRecipesCtrl(RecipesCtrl recipesCtrl) {
        this.recipesCtrl = recipesCtrl;
    }

    /**
     * To receive the recipe from the Recipes screen (main window)
     * @param recipe the recipe that is currently selected
     */
    public void setRecipe(Recipe recipe){
        this.currentRecipe=recipe;
    }
    /**
     * Called when "Add Step" is clicked.
     */
    @FXML
    public void onAddStep() {
        String stepText  = fieldStepString.getText();
        // Only add if the text is not empty
        if (stepText != null && !stepText.trim().isEmpty()) {
            PreparationStep step=new PreparationStep(stepText);
            currentRecipe.getSteps().add(step);
           // sendUpdate(currentRecipe);
            //refresh the main screen since we modified some of the data
            recipesCtrl.showRecipe(currentRecipe.getTitle());
            close();
        }
    }
    /*
    updates the database. this method is similar to sendPost from Add_Del_RecipeCtrl
     */
   /* public void sendUpdate(Recipe recipe){
        try{

            var client= ClientBuilder.newClient();
            var response=client.target("http://localhost:8080/api/recipe/edit")
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(recipe, MediaType.APPLICATION_JSON));
            Platform.runLater(() -> {
                if (response.getStatus() != 200) {
                    showAlert("Fail", "Failed to save step: " + response.getStatus());
                }
            }
            );
        } catch (Exception e){
            e.printStackTrace();
        }

    } */

    /**
     * Called when "Cancel" is clicked.
     */
    @FXML
    public void onCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) fieldStepString.getScene().getWindow();
        stage.close();
    }
    /**
     * sends an alert to the user, telling if the put was successful
     *
     * @param status  if the post was successful or not
     * @param message the message of the return status
     */
    public void showAlert(String status, String message){
        Alert alert= new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(status);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
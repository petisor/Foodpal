package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.PreparationStep;
import commons.Recipe;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ResourceBundle;

public class AddPreparationStepCtrl {

    @FXML
    private TextField fieldStepString;

    private RecipesCtrl recipesCtrl;

    private ResourceBundle resourceBundle;
    private Recipe currentRecipe;

    private final ServerUtils server;

    @Inject
    public AddPreparationStepCtrl(ServerUtils server){
        this.server=server;
    }
    /**
     * Sets the reference to the main controller so we can pass data back.
     */
    public void setMyRecipesCtrl(RecipesCtrl recipesCtrl) {
        this.recipesCtrl = recipesCtrl;
    }

    public void setResourceBundle(ResourceBundle resourceBundle) {
        this.resourceBundle = resourceBundle;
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
           try{
               PreparationStep step=new PreparationStep(stepText);
              PreparationStep saved=server.addPreparationStep(currentRecipe.getId(), step);
              currentRecipe.getSteps().add(saved);
               //refresh the main screen since we modified some of the data
               recipesCtrl.showRecipe(currentRecipe);
               close();
           } catch (Exception e) {
               e.printStackTrace();

               String errTitle = (resourceBundle != null && resourceBundle.containsKey("title.error"))
                       ? resourceBundle.getString("title.error")
                       : "Error";

               showAlert(errTitle, "Failed to save preparation step: " + e.getMessage());
           }

        } else {
            String warnTitle = (resourceBundle != null && resourceBundle.containsKey("title.warning"))
                    ? resourceBundle.getString("title.warning")
                    : "Warning";

            String warnMsg = (resourceBundle != null && resourceBundle.containsKey("alert.edit_step_no_empty"))
                    ? resourceBundle.getString("alert.edit_step_no_empty")
                    : "Step description can't be empty";

            showAlert(warnTitle, warnMsg);
        }

    }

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
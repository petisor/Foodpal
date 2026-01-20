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


public class EditStepCtrl {

    @FXML
    private TextField stepField;

    private final ServerUtils server;
    private RecipesCtrl recipesCtrl;
    private Recipe selectedRecipe;
    private PreparationStep stepEdit;
    private ResourceBundle resourceBundle;

    @Inject
    public EditStepCtrl(ServerUtils server){
        this.server=server;
    }
    public void setRecipesCtrl(RecipesCtrl recipesCtrl){
        this.recipesCtrl=recipesCtrl;
    }
    public void setRecipe(Recipe recipe){
        this.selectedRecipe=recipe;
    }

    /**
     * calling this sets the texts in the text field to the 'old' step
     * to make editing easier
     * @param preparationStep the text of the step that i want to edit
     */
    public void setStepEdit(PreparationStep preparationStep){
        this.stepEdit=preparationStep;
        if(preparationStep!=null){
            stepField.setText(preparationStep.getDescription());
        }
    }

    @FXML
    public void clickSave(){
        String newStepText=stepField.getText();
        if(newStepText!=null && !newStepText.trim().isEmpty()){
            stepEdit.setDescription(newStepText);
            server.updatePreparationStep(stepEdit.getId(), stepEdit);
            recipesCtrl.showRecipe(selectedRecipe);
            close();
        } else {
            String warningText="Warning";
            String msgText="Edited step description cannot be empty.";
            if(this.resourceBundle!=null){
                if(this.resourceBundle.containsKey("title.warning"))
                    warningText=this.resourceBundle.getString("title.warning");
                if(this.resourceBundle.containsKey("alert.edit_step_no_empty"))
                    msgText=this.resourceBundle.getString("alert.edit_step_no_empty");
            }
            showAlert(warningText, msgText);
        }
    }

    /**
     * Called when "Cancel" is clicked.
     */
    @FXML
    public void clickCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) stepField.getScene().getWindow();
        stage.close();
    }

    public void showAlert(String title, String message){
        Alert alert=new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    public void setResourceBundle(ResourceBundle resourceBundle) {
        this.resourceBundle = resourceBundle;
    }

}

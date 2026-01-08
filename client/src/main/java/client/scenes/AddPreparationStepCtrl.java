package client.scenes;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddPreparationStepCtrl {

    @FXML
    private TextField fieldStepString;

    private RecipesCtrl recipesCtrl;
    

    /**
     * Sets the reference to the main controller so we can pass data back.
     */
    public void setMyRecipesCtrl(RecipesCtrl recipesCtrl) {
        this.recipesCtrl = recipesCtrl;
    }

    /**
     * Called when "Add Step" is clicked.
     */
    @FXML
    public void onAddStep() {
        String step = fieldStepString.getText();
        // Only add if the text is not empty
        if (step != null && !step.trim().isEmpty()) {
            recipesCtrl.addPreparationStep(step);
            close();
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
}
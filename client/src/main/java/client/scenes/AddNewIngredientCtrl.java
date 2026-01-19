package client.scenes;

import client.utils.ServerUtils;
import commons.Ingredient;
import commons.NutritionalValue;
import com.google.inject.Inject;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddNewIngredientCtrl {

    private final ServerUtils server;
    private ObservableList<Ingredient> ingredientObservableList;

    @FXML
    private TextField nameField;

    @FXML
    private TextField proteinField;

    @FXML
    private TextField fatField;

    @FXML
    private TextField carbsField;

    private Ingredient addedIngredient;

    @Inject
    public AddNewIngredientCtrl(ServerUtils server) {
        this.server = server;
    }

    public void setObservableList(ObservableList<Ingredient> ingredientObservableList) {
        this.ingredientObservableList = ingredientObservableList;
    }

    @FXML
    private void clickApply() {
        try {
            String name = nameField.getText();
            double protein = Double.parseDouble(proteinField.getText());
            double fat = Double.parseDouble(fatField.getText());
            double carbs = Double.parseDouble(carbsField.getText());

            Ingredient ingredient = new Ingredient(
                    name,
                    new NutritionalValue(fat, protein, carbs)
            );

            Ingredient saved = server.addIngredient(ingredient);
            addedIngredient = saved;

            if (ingredientObservableList != null) {
                ingredientObservableList.add(saved);
            }

            ((Stage) nameField.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void clickBack() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    public Ingredient getAddedIngredient() {
        return addedIngredient;
    }
}

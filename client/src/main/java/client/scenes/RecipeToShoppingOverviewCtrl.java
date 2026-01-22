package client.scenes;

import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class RecipeToShoppingOverviewCtrl implements Initializable {

    @FXML
    ListView<String> ingredientsListView;
    @FXML
    Button addIngredientBtn;
    @FXML
    Button removeIngredientBtn;
    @FXML
    Button confirmBtn;
    @FXML
    Button cancelBtn;
    @FXML
    Button editAmount;

    private ResourceBundle resourceBundle;

    ObservableList<String> ingredientItems = FXCollections.observableArrayList();
    private ShoppingListCtrl shoppingListCtrl;
    private List<ShoppingItem> savedList=new ArrayList<>();
    private Add_Del_IngredientCtrl addDelIngredientCtrl;
    private String currentRecipeTitle = "";

    public void setShoppingListCtrl(ShoppingListCtrl ctrl) {
        this.shoppingListCtrl = ctrl;
    }

    public void setRecipe(Recipe recipe) {
        this.currentRecipeTitle = recipe.getTitle();
        if (recipe.getIngredients() != null) {
            for (RecipeIngredient ing : recipe.getIngredients()) {
               double amount = ing.getAmount();
               Unit unit = ing.getUnit();

               if (unit != null) {
                   amount *= recipe.getScaleFactor();
               }

               ShoppingItem si = new ShoppingItem(ing.getIngredient(), amount, unit);

               String str = si.toString() + " (" + recipe.getTitle() + ") ";
               String str2 = recipe.getTitle();

               ingredientItems.add(str);
               si.setRName(str2);
               savedList.add(si);
            }
        }
        ingredientsListView.setItems(ingredientItems);
    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {
        this.resourceBundle=resourceBundle;
        addIngredientBtn.setOnAction(e -> addIngredient());
        removeIngredientBtn.setOnAction(e->removeIngredient());
        confirmBtn.setOnAction(e -> confirm());
        cancelBtn.setOnAction(e -> ((Stage) cancelBtn.getScene().getWindow()).close());
        editAmount.setOnAction(e->editIngredient());
    }

    private void addIngredient() {
        if (addDelIngredientCtrl == null) {
            showAlert("Error", "Ingredient dialog not available.");
            return;
        }

        RecipeIngredient ri = addDelIngredientCtrl.addIngredient(resourceBundle);
        if (ri == null) return;

        ShoppingItem item = new ShoppingItem(ri.getIngredient(), ri.getAmount(), ri.getUnit());

        item.setRName(currentRecipeTitle);

        ingredientItems.add(item.toString() + " (" + currentRecipeTitle + ") ");
        savedList.add(item);
        refreshListView();
    }


    private void removeIngredient() {
        int  selectedIngredient = ingredientsListView.getSelectionModel().getSelectedIndex();
        if (selectedIngredient>=0) {
            ingredientItems.remove(selectedIngredient);
            savedList.remove(selectedIngredient);
            refreshListView();
        }
    }

    void confirm() {
        if (shoppingListCtrl == null) {
            System.out.println("ShoppingListCtrl not ready.");
            return;
        }

        for (ShoppingItem item : savedList) {
            shoppingListCtrl.getShoppingList().addItem(item);
            if(!item.getRName().isEmpty())
            shoppingListCtrl.getShoppingItems().add(
                    item.getAmount() + " " +
                            (getUnitText(item.getUnit(), item.getAmount())) + " " +
                            item.getIngredient().getName()+" ("+
                            item.getRName()+") "
            );
            else
                shoppingListCtrl.getShoppingItems().add(
                        item.getAmount() + " " +
                                (getUnitText(item.getUnit(), item.getAmount())) + " " +
                                item.getIngredient().getName()+" "
                );
        }

        shoppingListCtrl.refreshListView();

        System.out.println("Ingredients added to shopping list.");

        ((Stage) confirmBtn.getScene().getWindow()).close();
    }
    public void editIngredient() {
        int  selectedIngredient = ingredientsListView.getSelectionModel().getSelectedIndex();
        if (selectedIngredient<0) {
            return;
        }
            Dialog<ButtonType> dialog = new Dialog<>();
            String title = "Edit Ingredient";
            String header = "Enter new ingredient amount below:";
            String promptAmount = "Ingredient amount";
            String lblAmount = "Amount:";
            String lblUnit = "Unit:";

            if (resourceBundle != null) {
                if(resourceBundle.containsKey("title.edit_ingredient")) title = resourceBundle.getString("title.edit_ingredient");
                if(resourceBundle.containsKey("header.enter_new_amount")) header = resourceBundle.getString("header.enter_new_amount");
                if(resourceBundle.containsKey("prompt.amount")) promptAmount = resourceBundle.getString("prompt.amount");
                if(resourceBundle.containsKey("label.amount")) lblAmount = resourceBundle.getString("label.amount");
                if(resourceBundle.containsKey("label.unit")) lblUnit = resourceBundle.getString("label.unit");
            }
            dialog.setTitle(title);
            dialog.setHeaderText(header);
            TextField nameField = new TextField();
            nameField.setPromptText(promptAmount);
            ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
            unitChoice.setId("edit-unit-choice");
            unitChoice.setValue(Unit.Gram);
            VBox box = new VBox(10);
            box.setStyle("-fx-padding: 10;");
            box.getChildren().addAll(
                    new Label(lblAmount), nameField,
                    new Label(lblUnit), unitChoice
            );

            dialog.getDialogPane().setContent(box);
            dialog.getDialogPane().getButtonTypes()
                .addAll(ButtonType.OK, ButtonType.CANCEL);

            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return;

            }
            Unit unit = unitChoice.getValue();
            double newAmount;
            try {
            newAmount = Double.parseDouble(nameField.getText());
            if (newAmount <= 0) return;
            } catch (NumberFormatException e) {
                return;
            }
            savedList.get(selectedIngredient).setUnit(unit);
            savedList.get(selectedIngredient).setAmount(newAmount);
            ShoppingItem shoppingItem=savedList.get(selectedIngredient);
            String newName;
            if(!shoppingItem.getRName().isEmpty())
                newName=shoppingItem.getIngredient().getName()+" ("+shoppingItem.getRName()+") "+shoppingItem.getAmount()+" "+shoppingItem.getUnit();
            else
                newName=shoppingItem.getIngredient().getName()+" "+shoppingItem.getAmount()+" "+shoppingItem.getUnit();
        ingredientItems.set(selectedIngredient, newName);
            refreshListView();

    }
    public List<ShoppingItem> getShoppingList()
    {
        return savedList;
    }

    public void refreshListView() {
        if (ingredientsListView != null) {
            ingredientsListView.setItems(ingredientItems);
        }
    }

    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getUnitText(Unit unit, double amount) {
        if (unit == null) return "";
        String key = "unit." + unit.name().toLowerCase();
        if (resourceBundle != null && resourceBundle.containsKey(key)) {
            return resourceBundle.getString(key);
        }
        return unit.getDisplayUnit(amount);
    }

    public void setAddDelIngredientCtrl(Add_Del_IngredientCtrl ctrl) {
        this.addDelIngredientCtrl = ctrl;
    }
}
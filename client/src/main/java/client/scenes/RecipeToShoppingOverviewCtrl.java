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

    public void setShoppingListCtrl(ShoppingListCtrl ctrl) {
        this.shoppingListCtrl = ctrl;
    }

    public void setRecipe(Recipe recipe) {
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
        Dialog<ButtonType> dialog = new Dialog<>();

        String title = "Add Ingredient";
        String header = "Enter ingredient details below:";
        String promptName = "Ingredient name";
        String promptAmount = "Amount";
        String lblName = "Name:";
        String lblAmount = "Amount:";
        String lblUnit = "Unit:";

        if (resourceBundle != null) {
            if(resourceBundle.containsKey("title.add_ingredient")) title = resourceBundle.getString("title.add_ingredient");
            if(resourceBundle.containsKey("header.enter_ingredient_details")) header = resourceBundle.getString("header.enter_ingredient_details");
            if(resourceBundle.containsKey("prompt.ingredient_name")) promptName = resourceBundle.getString("prompt.ingredient_name");
            if(resourceBundle.containsKey("prompt.amount")) promptAmount = resourceBundle.getString("prompt.amount");
            if(resourceBundle.containsKey("label.name")) lblName = resourceBundle.getString("label.name") + ":";
            if(resourceBundle.containsKey("label.amount")) lblAmount = resourceBundle.getString("label.amount");
            if(resourceBundle.containsKey("label.unit")) lblUnit = resourceBundle.getString("label.unit");
        }
        dialog.setTitle(title);
        dialog.setHeaderText(header);

        TextField nameField = new TextField();
        nameField.setPromptText(promptName);

        TextField amountField = new TextField();
        amountField.setPromptText(promptAmount);

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);
        unitChoice.setId("edit-unit-choice");

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label(lblName), nameField,
                new Label(lblAmount), amountField,
                new Label(lblUnit), unitChoice
        );
        ButtonType ok = new ButtonType(resourceBundle.getString("button.ok"), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(resourceBundle.getString("button.cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(ok, cancel);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ok) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showAlert(resourceBundle.getString("title.invalid_input"),
                    resourceBundle.getString("alert.field_required"));
            return;
        }


        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
        } catch (NumberFormatException e) {
            showAlert(resourceBundle.getString("title.invalid_input"),
                    resourceBundle.getString("alert.enter_valid_number"));
            return;
        }

        Unit unit = unitChoice.getValue();
        Ingredient ingredient = new Ingredient(name, new NutritionalValue(0, 0, 0));
        ShoppingItem shoppingItem=new ShoppingItem(ingredient, amount, unit);
        ingredientItems.add(shoppingItem.toString());
        savedList.add(shoppingItem);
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


}
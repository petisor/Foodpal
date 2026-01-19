package client.scenes;

import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecipeToShoppingOverviewCtrl {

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

    @FXML
    public void initialize() {
        addIngredientBtn.setOnAction(e -> addIngredient());
        removeIngredientBtn.setOnAction(e->removeIngredient());
        confirmBtn.setOnAction(e -> confirm());
        cancelBtn.setOnAction(e -> ((Stage) cancelBtn.getScene().getWindow()).close());
        editAmount.setOnAction(e->editIngredient());
    }

    private void addIngredient() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Ingredient");
        dialog.setHeaderText("Enter ingredient details below:");

        TextField nameField = new TextField();
        nameField.setPromptText("Ingredient name");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);
        unitChoice.setId("edit-unit-choice");

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Amount:"), amountField,
                new Label("Unit:"), unitChoice
        );
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
        } catch (NumberFormatException e) {
            amount = 1;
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
                            item.getUnit().getDisplayUnit(item.getAmount()) + " " +
                            item.getIngredient().getName()+" ("+
                            item.getRName()+") "
            );
            else
                shoppingListCtrl.getShoppingItems().add(
                        item.getAmount() + " " +
                                item.getUnit().getDisplayUnit(item.getAmount()) + " " +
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
            dialog.setTitle("Edit Ingredient");
            dialog.setHeaderText("Enter new ingredient ammount below:");
            TextField nameField = new TextField();
            nameField.setPromptText("Ingredient amount");
            ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
            unitChoice.setId("edit-unit-choice");
            unitChoice.setValue(Unit.Gram);
            VBox box = new VBox(10);
            box.setStyle("-fx-padding: 10;");
            box.getChildren().addAll(
                    new Label("Amount:"), nameField,
                    new Label("Unit:"), unitChoice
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

}
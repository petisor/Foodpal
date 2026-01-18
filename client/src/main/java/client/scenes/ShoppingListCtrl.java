package client.scenes;

import com.google.inject.Inject;
import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.Optional;

/**
 * Controller for the shopping list screen.
 * Supports adding items manually or from recipes.
 */
public class ShoppingListCtrl {

    @FXML
    private ListView<String> shoppingListView;

    private final ObservableList<String> shoppingItems = FXCollections.observableArrayList();
    private final ShoppingList shoppingList = new ShoppingList();
    private PrimaryCtrl primaryCtrl;

    public ShoppingListCtrl() {}

    @Inject
    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    @FXML
    public void initialize() {
        if (shoppingListView != null) {
            shoppingListView.setItems(shoppingItems);
        }
    }

    /** Goes back to the welcome screen. */
    @FXML
    private void clickBack() {
        System.out.println("Returning to Welcome.");
        if (primaryCtrl != null) primaryCtrl.showWelcome();
    }

    /** Adds ingredients from a recipe. */
    public void addRecipeIngredients(Recipe recipe) {
        if (recipe == null || recipe.getIngredients() == null) {
            System.out.println("No ingredients found in recipe.");
            return;
        }

        for (RecipeIngredient ing : recipe.getIngredients()) {
            // Default to 1 Piece if recipe has only names (our current situation where a recipe only has names, not amount/unit)
            ShoppingItem item = new ShoppingItem(ing.getIngredient(), 1, Unit.Piece);
            shoppingList.addItem(item);
            shoppingItems.add("1 " + Unit.Piece.getUnit() + " " + ing.getIngredientName() +
                    " (from " + recipe.getTitle() + ")");
        }

        refreshListView();
        System.out.println("Added all ingredients from '" + recipe.getTitle() + "'.");
    }

    /** pop up screen to manually add ingredient with name, amount, and unit. */
    @FXML
    private void clickAddIngredient() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Ingredient");
        dialog.setHeaderText("Enter ingredient details below:");

        // Create input fields
        TextField nameField = new TextField();
        nameField.setPromptText("Ingredient name");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);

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
        ShoppingItem item = new ShoppingItem(ingredient, amount, unit);
        shoppingList.addItem(item);
        shoppingItems.add(amount + " " + unit.getUnit() + " " + name);

        refreshListView();
        System.out.println("Added manually: " + amount + " " + unit.getUnit() + " " + name);
    }

    /** removes selected item. */
    @FXML
    private void clickRemove() {
        int index = shoppingListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            System.out.println("No item selected to remove.");
            return;
        }
        shoppingItems.remove(index);
        if (index < shoppingList.getItems().size()) shoppingList.getItems().remove(index);
        refreshListView();
        System.out.println("Item removed.");
    }

    /** clears all items. */
    @FXML
    private void clickReset() {
        shoppingItems.clear();
        shoppingList.clear();
        refreshListView();
        System.out.println("Shopping list cleared.");
    }

    /** Saves the shopping list as a .txt file allowing the user to choose where to save it. */
    @FXML
    private void clickDownload() {
        if (shoppingItems.isEmpty()) {
            System.out.println("Shopping list is empty. Nothing to save.");
            return;
        }

        // let user choose where to save
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save Shopping List");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("shopping_list.txt");

        java.io.File file = fileChooser.showSaveDialog(null);
        if (file == null) {
            System.out.println("Save cancelled");
            return;
        }

        try {
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write("Shopping List\n\n");

            for (String item : shoppingItems) {
                writer.write("- " + item + "\n");
            }

            writer.write("\n--- End of List ---\n");
            writer.close();

            System.out.println("Shopping list saved to " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    /** this method keeps refreshing the shopping list to avoid the ingredient entries from dissapearing */
    public void refreshListView() {
        if (shoppingListView != null) {
            shoppingListView.setItems(FXCollections.observableArrayList(shoppingItems));
        }
    }

    public ShoppingList getShoppingList() { return shoppingList; }
    public ObservableList<String> getShoppingItems() { return shoppingItems; }
}

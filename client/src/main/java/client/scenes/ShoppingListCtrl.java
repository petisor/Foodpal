package client.scenes;

import com.google.inject.Inject;
import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the shopping list screen.
 * Supports adding items manually or from recipes.
 * I put initializable so it has access to the value of resourceBundle
 */
public class ShoppingListCtrl implements Initializable {

    @FXML
    private ListView<String> shoppingListView;

    private final ObservableList<String> shoppingItems = FXCollections.observableArrayList();
    private final ShoppingList shoppingList = new ShoppingList();
    private PrimaryCtrl primaryCtrl;

    private ResourceBundle resourceBundle;

    public ShoppingListCtrl() {}

    @Inject
    public void setPrimaryCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {
        this.resourceBundle=resourceBundle;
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

    /** pop up screen to manually add ingredient with name, amount, and unit. */
    @FXML
    private void clickAddIngredient() {
        Dialog<ButtonType> dialog = new Dialog<>();

        String title = "Add Ingredient";
        String header = "Enter ingredient details below:";
        String promptName = "Ingredient name";
        String promptAmount = "Amount";
        String lblName = "Name:";
        String lblAmount = "Amount:";
        String lblUnit = "Unit:";
        if (resourceBundle != null) {
            if(resourceBundle.containsKey("title.add_ingredient"))
                title = resourceBundle.getString("title.add_ingredient");
            if(resourceBundle.containsKey("header.enter_ingredient_details"))
                header = resourceBundle.getString("header.enter_ingredient_details");
            if(resourceBundle.containsKey("prompt.ingredient_name"))
                promptName = resourceBundle.getString("prompt.ingredient_name");
            if(resourceBundle.containsKey("prompt.amount"))
                promptAmount = resourceBundle.getString("prompt.amount");
            if(resourceBundle.containsKey("label.name"))
                lblName = resourceBundle.getString("label.name") + ":";
            if(resourceBundle.containsKey("label.amount"))
                lblAmount = resourceBundle.getString("label.amount") + ":";
            if(resourceBundle.containsKey("label.unit"))
                lblUnit = resourceBundle.getString("label.unit");
        }
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        // Create input fields
        TextField nameField = new TextField();
        nameField.setPromptText(promptName);

        TextField amountField = new TextField();
        amountField.setPromptText(promptAmount);

        ChoiceBox<Unit> unitChoice = new ChoiceBox<>(FXCollections.observableArrayList(Unit.values()));
        unitChoice.setValue(Unit.Gram);

        VBox box = new VBox(10);
        box.setStyle("-fx-padding: 10;");
        box.getChildren().addAll(
                new Label(lblName), nameField,
                new Label(lblAmount), amountField,
                new Label(lblUnit), unitChoice
        );
        dialog.getDialogPane().setContent(box);

        ButtonType ok = new ButtonType(resourceBundle.getString("button.ok"), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(resourceBundle.getString("button.cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(ok, cancel);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ok) return;


        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle(resourceBundle.getString("title.invalid_input"));
            a.setHeaderText(null);
            a.setContentText(resourceBundle.getString("alert.field_required"));
            a.showAndWait();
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
        String key = "unit." + unit.name().toLowerCase();
        String unitText = (resourceBundle != null && resourceBundle.containsKey(key))
                ? resourceBundle.getString(key)
                : unit.getDisplayUnit(amount);

        shoppingItems.add(amount + " " + unitText + " " + name);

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

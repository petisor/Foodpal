package client.scenes;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

public class WelcomeCtrl implements Initializable {

    private PrimaryCtrl pc;

    @Inject
    public WelcomeCtrl(PrimaryCtrl pc) {
        this.pc = pc;
    }

    @FXML
    private void clickMyRecipes() {
        System.out.println("My recipes button clicked!");
        pc.showRecipes();
    }

    @FXML
    private void clickShoppingList() {
        System.out.println("Shopping list button clicked!");
        pc.showShoppingList();
    }

    @FXML
    private void clickFavourites() {
        pc.showFavourites();
    }

    @FXML
    private void clickIngredients() {
        System.out.println("Ingredients button clicked!");
        pc.showIngredients();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}

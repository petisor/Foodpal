package client.scenes;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class WelcomeCtrl implements Initializable {

    private PrimaryCtrl pc;
    @Inject
    public WelcomeCtrl(PrimaryCtrl pc)
    {
        this.pc=pc;
    }

  @FXML
    private void clickMyRecipes() {
        System.out.println("My recipes button clicked!");
        pc.showMyRecipes();
    }

   @FXML
    private void clickShoppingList() {
        System.out.println("Shopping list button clicked!");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}

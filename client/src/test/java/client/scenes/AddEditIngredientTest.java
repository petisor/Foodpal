package client.scenes;

import client.scenes.Add_Del_IngredientCtrl;
import javafx.stage.Stage;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;


@ExtendWith(ApplicationExtension.class)
public class AddEditIngredientTest {

    Add_Del_IngredientCtrl ctrl;

    @Start
    private void start(Stage stage) {
        ctrl = new Add_Del_IngredientCtrl();
        stage.show();
    }
}

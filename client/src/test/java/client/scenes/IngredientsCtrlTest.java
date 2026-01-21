package client.scenes;

import client.utils.ServerUtils;
import commons.Ingredient;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(ApplicationExtension.class)
@Disabled("Skipping GUI tests on CI")
public class IngredientsCtrlTest {

    private IngredientsCtrl controller;
    private ListView<Ingredient> ingredientListView;
    private TextField searchField;
    private Button refreshButton;

    @BeforeEach
    void checkHeadless() {
        String ci = System.getenv("CI");
        Assumptions.assumeTrue(ci == null || !ci.equals("true"), "Skipping GUI tests in CI");
    }

    @Start
    private void start(Stage stage) {
        ingredientListView = new ListView<>();
        searchField = new TextField();
        refreshButton = new Button("⟳");

        ServerUtils stubServer = new ServerUtils() {
            @Override
            public ArrayList<Ingredient> getAllIngredientsFromDatabase() {
                ArrayList<Ingredient> list = new ArrayList<>();
                list.add(new Ingredient("Tomato", null));
                list.add(new Ingredient("Cheese", null));
                return list;
            }
        };

        controller = new IngredientsCtrl(
                null,
                stubServer,
                new Add_Del_IngredientCtrl(stubServer)
        );

        controller.ingredientListView = ingredientListView;
        controller.searchField = searchField;

        VBox root = new VBox(searchField, refreshButton, ingredientListView);
        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("Ingredients Test");
        stage.show();
    }

    @Test
    void ingredientListIsPopulated() {
        controller.clickRefresh();
        assertNotNull(ingredientListView);
        assertEquals(2, ingredientListView.getItems().size());
    }

    @Test
    void searchFiltersIngredients() {
        controller.clickRefresh();
        searchField.setText("Tom");
        controller.searchIngredient();
        assertEquals(1, ingredientListView.getItems().size());
        assertEquals("Tomato", ingredientListView.getItems().get(0).getName());
    }

    @Test
    void clickingRefreshReloadsList() {
        searchField.setText("Nonexistent");
        controller.searchIngredient();
        assertEquals(0, ingredientListView.getItems().size());
        controller.clickRefresh();
        assertEquals(2, ingredientListView.getItems().size());
    }

    @Test
    void selectingIngredientSetsSelectedIngredient() {
        controller.clickRefresh();

        Ingredient first = ingredientListView.getItems().get(0);
        ingredientListView.getSelectionModel().select(first);

        assertEquals(first, ingredientListView.getSelectionModel().getSelectedItem());
    }

    @Test
    void emptySearchShowsAllIngredients() {
        controller.clickRefresh();
        searchField.setText("");
        controller.searchIngredient();

        assertEquals(2, ingredientListView.getItems().size());
    }

    @Test
    void searchIsCaseInsensitive() {
        controller.clickRefresh();
        searchField.setText("toMa");
        controller.searchIngredient();

        assertEquals(1, ingredientListView.getItems().size());
        assertEquals("Tomato", ingredientListView.getItems().get(0).getName());
    }

    @Test
    void deletingIngredientRemovesItFromList() {
        controller.clickRefresh();

        Ingredient ingredient = ingredientListView.getItems().get(0);
        ingredientListView.getSelectionModel().select(ingredient);

        controller.ingredientObservableList.remove(ingredient);

        assertEquals(1, ingredientListView.getItems().size());
    }

}

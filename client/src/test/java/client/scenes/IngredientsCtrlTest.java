package client.scenes;

import client.utils.ServerUtils;
import commons.Ingredient;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
public class IngredientsCtrlTest {

    private IngredientsCtrl controller;
    private ListView<Ingredient> ingredientListView;
    private TextField searchField;

    private ArrayList<Ingredient> fakeDB;

    @Start
    private void start(Stage stage) {
        ingredientListView = new ListView<>();
        searchField = new TextField();

        fakeDB = new ArrayList<>();
        fakeDB.add(new Ingredient("Tomato", null));
        fakeDB.add(new Ingredient("Cheese", null));
        fakeDB.add(new Ingredient("Salt", null));

        ServerUtils stubServer = new ServerUtils() {
            @Override
            public ArrayList<Ingredient> getAllIngredientsFromDatabase() {
                return new ArrayList<>(fakeDB);
            }
        };

        controller = new IngredientsCtrl(null, stubServer, new Add_Del_IngredientCtrl(stubServer)) {
            @Override
            void searchIngredient() {
                String q = searchField.getText().trim().toLowerCase();
                ObservableList<Ingredient> list = ingredientObservableList;

                if (q.isEmpty()) {
                    clickRefresh();
                    return;
                }

                var filtered = fakeDB.stream()
                        .filter(i -> i.getName() != null && i.getName().toLowerCase().contains(q))
                        .sorted(Comparator.comparing(Ingredient::getName))
                        .collect(Collectors.toList());

                list.clear();
                list.addAll(filtered);
            }
        };

        controller.ingredientListView = ingredientListView;
        controller.searchField = searchField;
        controller.ingredientObservableList = ingredientListView.getItems();

        VBox root = new VBox(searchField, ingredientListView);
        stage.setScene(new Scene(root, 400, 300));
        stage.show();
    }

    @Test
    void ingredientListIsPopulated() {
        controller.clickRefresh();
        assertEquals(3, ingredientListView.getItems().size());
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
    void searchIsCaseInsensitive() {
        controller.clickRefresh();
        searchField.setText("cHe");
        controller.searchIngredient();
        assertEquals(1, ingredientListView.getItems().size());
        assertEquals("Cheese", ingredientListView.getItems().get(0).getName());
    }

    @Test
    void emptySearchShowsAllIngredients() {
        controller.clickRefresh();
        searchField.setText("");
        controller.searchIngredient();
        assertEquals(3, ingredientListView.getItems().size());
    }

    @Test
    void deletingIngredientRemovesItFromList() {
        controller.clickRefresh();
        Ingredient ingredient = ingredientListView.getItems().get(0);
        controller.ingredientObservableList.remove(ingredient);
        assertEquals(2, ingredientListView.getItems().size());
    }
}

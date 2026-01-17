//package client.scenes;
//
//import javafx.event.ActionEvent;
//import javafx.fxml.FXML;
//import javafx.fxml.Initializable;
//import javafx.scene.control.ListView;
//import javafx.scene.control.TextField;
//import javafx.stage.Stage;
//
//import java.net.URL;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.ResourceBundle;
//import java.util.stream.Collectors;
//
//public class AddIngredientToRecipe implements Initializable {
//
//    //hardcoded ingredients
//    ArrayList<String> ingredients = new ArrayList<>(
//            Arrays.asList("chocolate", "cucumber", "egg", "milk", "fish")
//    );
//
//    @FXML
//    private TextField searchBar;
//
//    @FXML
//    private ListView<String> listView;
//
//    private RecipesCtrl recipesCtrl;
//
//    public void setMyRecipesCtrl(RecipesCtrl ctrl) {
//        this.recipesCtrl = ctrl;
//    }
//
//
//    @FXML
//    void search(ActionEvent event) {
//        listView.getItems().clear();
//        listView.getItems().addAll(searchList(searchBar.getText(), ingredients));
//    }
//
//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        listView.getItems().addAll(ingredients);
//
//        listView.setOnMouseClicked(event -> {
//            if (event.getClickCount() == 2) {
//                String selected = listView.getSelectionModel().getSelectedItem();
//                if (selected != null && recipesCtrl != null) {
//                    recipesCtrl.addIngredientToRecipe(selected);
//
//                    Stage stage = (Stage) listView.getScene().getWindow();
//                    stage.close();
//                }
//            }
//        });
//    }
//
//    private List<String> searchList(String searchWords, List<String> listOfStrings) {
//
//        List<String> searchWordsArray = Arrays.asList(searchWords.trim().split(" "));
//
//        return listOfStrings.stream().filter(input -> {
//            return searchWordsArray.stream().allMatch(word ->
//                    input.toLowerCase().contains(word.toLowerCase()));
//        }).collect(Collectors.toList());
//    }
//}
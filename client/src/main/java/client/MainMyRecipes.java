package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainMyRecipes extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static URL getLocation(String path) {
        return MainMyRecipes.class.getClassLoader().getResource(path);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader fxml = new FXMLLoader();
            fxml.setLocation(getLocation("client/scenes/Recipes.fxml"));
            Scene scene = new Scene(fxml.load());
            primaryStage.setScene(scene);
            primaryStage.setTitle("FoodPal");
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

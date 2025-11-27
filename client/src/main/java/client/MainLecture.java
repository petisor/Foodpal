package client;

import java.net.URL;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainLecture extends Application {

    public static void main(String[] args) {
        launch(args);
    }
    private static final Injector INJECTOR = Guice.createInjector( new MyModule ());
    private static final MyFXML FXML = new MyFXML ( INJECTOR );

    /**
     * loads the scene builder app
     * @param primaryStage the stage that displays the scene
     * @throws Exception if it fails to load scene
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxml = new FXMLLoader();
        fxml.setLocation(getClass().getResource("/client/scenes/addRecipe.fxml"));
        Scene scene = new Scene(fxml.load());
        primaryStage.setScene(scene);
        primaryStage.show();

    }


    private static URL getLocation(String path) {
        return MainLecture.class.getClassLoader().getResource(path);
    }

}
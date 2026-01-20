/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import client.scenes.IngredientsCtrl;
import client.scenes.PrimaryCtrl;
import client.scenes.RecipesCtrl;
import client.scenes.ShoppingListCtrl;
import client.scenes.WelcomeCtrl;
import client.utils.ServerUtils;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class Main extends Application {

    public static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = INJECTOR.getInstance(MyFXML.class);

    public static void main(String[] args) throws URISyntaxException, IOException {
        launch();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        var serverUtils = INJECTOR.getInstance(ServerUtils.class);
        if (!serverUtils.isServerAvailable()) {
            var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
            System.err.println(msg);
            return;
        }
        //the configService for languages
        var configService=INJECTOR.getInstance(client.utils.ConfigService.class);
        String appLanguage=configService.getConfig().getAppLanguage();
        var locale=new Locale(appLanguage);
        var bundle= ResourceBundle.getBundle("client.messages", locale);

        System.out.println("test bundle:" + bundle.getString("label.title"));

        var welcome = FXML.load(WelcomeCtrl.class, bundle,  "client", "scenes", "Welcome.fxml");
        var recipes = FXML.load(RecipesCtrl.class, bundle, "client", "scenes", "Recipes.fxml");
        var shoppingList = FXML.load(ShoppingListCtrl.class,bundle, "client", "scenes", "ShoppingList.fxml");
        var ingredients = FXML.load(IngredientsCtrl.class, bundle, "client", "scenes", "Ingredients.fxml");

        var primaryCtrl = INJECTOR.getInstance(PrimaryCtrl.class);
        primaryCtrl.init(primaryStage, welcome, recipes, shoppingList, ingredients);
    }
}

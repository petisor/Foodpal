# README TEAM 43

To run the template project from the command line, you either need to
have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven
wrapper (`mvnw`). You can then execute

	mvn -pl server -am spring-boot:run

to run the server and

	mvn -pl client -am javafx:run

to run the client. Please note that the server needs to be running, before you can start the client.

By default the client stores its local state (favorites, language, filters, server URL) in `client_config.json`.
To run two clients with independent local state, start them with different config files using the following commands:

mvn -pl client -am javafx:run "-Djavafx.args=--cfg=clientA.json"
mvn -pl client -am javafx:run "-Djavafx.args=--cfg=clientB.json"

The program opens our welcome screen when ran initially. There are 4 buttons on the welcome screen, the main one being
"Get inspiration" where all the recipes are.
With the top part of the screen there exists a drop-down menu with the flags where it is possible to change the language
of the buttons. Just right part of it there exists the menu to filter by languages of the recipes. There are 3 buttons
on the top right part of the screen. The left-most one makes you able to sub/unsub from websockets. The circular arrow 
button is for manual refresh in case there is a server problem or you choose to turn websocket(s) off. With the 
right-most button, there is a drop down menu where you can delete every recipe, clone or download a recipe as txt.
There is add/delete buttons on the left bottom side of the screen. With right bottom side it is possible to set a
serving and a scale factor for a recipe. Scale factor is client sided but servings is server sided. You need to click
"apply" to save the changes you made to servings/scale factor. The "Reset" button resets the scale factor (to 1).
It is possible to see the inferred nutrition by clicking "Nutrition info". There are "Add ingredient", 
"Delete Ingredient", "Edit ingredient" and "Add recipe ingredients to shopping list" buttons to work with ingredients
and there are "Add step", "Delete" and "Edit" for preparation steps. Most of them are pretty straightforward. In
"Add ingredient" the user can see the created ingredients, if the wanted ingredient does not exist yet, the user can
add a new ingredient by clicking the "Add new ingredient" part on the pop-up without turning back to the ingredients 
page. Also it is possible to filter by the "type" of the food on the top side, right part of the languages part. 

"My favourites" part is extremely similar to the "Get inspiration" page, however there are 2 main changes.
The first change is that (obviously) only the favourites are listed. Every functionality is still usable in that page.
The second change is that you are able to delete all of your favourites on your client when you click the "..." button
on the top right side of the screen.

"Shopping List" is the 3rd button that is on the welcome screen where you can see your shopping list. It is possible to
see de added ingredients from the recipes, add a new item, remove or reset. Also it is possible to download the shopping
list anywhere in the user's pc.

"Ingredients" button is the last button on the welcome screen where all ingredients can be seen with nutritional values,
names and how many recipes an ingredient is being used in. It is possible to add/delete ingredients from the bottom left
part of the screen. When an ingredient is clicked, there exists a pencil button on the middle/bottom side nutritional
values part. It is possible to edit the selected ingredient.



We tried to implement every addition in the backlog with extra additions.

Our meaningful addition to 4.2 is WebSocket subscriptions are able to be controlled by the user.

WebSocket subscriptions: The client supports live updates via a WebSocket connection to the server (/ws). In the Recipes screen there is a Subscriptions menu with checkboxes for Recipes (list), Ingredients, and Preparation steps: when a checkbox is enabled, the client subscribes to that update channel and automatically refreshes when another client adds/edits/deletes data; when disabled, live updates for that channel stop and you can still use the manual Refresh button. Subscriptions are enabled by default so two clients running at the same time will normally stay in sync automatically.

We implemented 4.3 totally.

We implemented 4.4 and added the functionality to filter by the recipe type and it is possible to delete all of your
favourites in "my favourites" page.

We implemented 4.5 and added the functionality to make it possible to download it to anywhere on the computer from the 
button.

4.6 Live language switch & Internalization

We implemented a comprehensive internationalization system that allows users to customize their experience through two distinct controls. First, a flag indicator instantly switches the application's interface language with preferences persisting across restarts. Second, a separate "Filter Languages" menu gives users precise control over which recipes are displayed, allowing them to select multiple languages simultaneously based on what they can understand. Users can also view or modify a specific recipe's language setting by pressing the "Edit" button for recipes. We achieved full coverage of the backlog and expanded the feature set by including two additional languages—supporting five fully translated languages (English, Dutch, German, Romanian, and Spanish) instead of the three required. The implementation strictly adheres to JavaFX ResourceBundle standards.

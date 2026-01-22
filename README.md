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

WebSocket subscriptions: The client supports live updates via a WebSocket connection to the server (/ws). In the Recipes screen there is a Subscriptions menu with checkboxes for Recipes (list), Ingredients, and Preparation steps: when a checkbox is enabled, the client subscribes to that update channel and automatically refreshes when another client adds/edits/deletes data; when disabled, live updates for that channel stop and you can still use the manual Refresh button. Subscriptions are enabled by default so two clients running at the same time will normally stay in sync automatically.
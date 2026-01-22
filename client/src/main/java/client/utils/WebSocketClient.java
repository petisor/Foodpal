package client.utils;

import com.google.gson.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.*;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

public class WebSocketClient implements WebSocket.Listener {
    private WebSocket webSocket;
    private final Gson gson = new Gson();
    private final String serverUrl;

    private final Map<String, Consumer<JsonObject>> componentCallbacks = new HashMap<>();
    private final Set<String> pendingSubscriptions = new HashSet<>();

    public WebSocketClient(String serverUrl) {
        this.serverUrl = serverUrl;
        connect();
    }

    public void connect() {
        try {
            HttpClient.newHttpClient()
                    .newWebSocketBuilder()
                    .buildAsync(URI.create(serverUrl), this);
        } catch (Exception e) {
            System.err.println("Failed to connect to WebSocket: " + e.getMessage());
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        this.webSocket = webSocket;
        webSocket.request(1);
        System.out.println("Connected to: " + serverUrl);

        // flush pending subscriptions that were requested before connection opened
        for (String component : new HashSet<>(pendingSubscriptions)) {
            JsonObject subscription = new JsonObject();
            subscription.addProperty("type", "subscribe");
            subscription.addProperty("component", component);
            sendMessage(subscription);
        }
        pendingSubscriptions.clear();

        for (String component : componentCallbacks.keySet()) {
            JsonObject subscription = new JsonObject();
            subscription.addProperty("type", "subscribe");
            subscription.addProperty("component", component);
            sendMessage(subscription);
        }
    }


    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        String message = data.toString();

        Platform.runLater(() -> {
            try {
                JsonObject json = JsonParser.parseString(message).getAsJsonObject();
                String type = json.get("type").getAsString();

                switch (type) {
                    case "recipe_list":
                        handleRecipeListUpdate(json);
                        break;
                    case "ingredients_update":
                        handleIngredientsUpdate(json);
                        break;
                    case "steps_update":
                        handleStepsUpdate(json);
                        break;
                    case "recipes_deleted":      // unified for delete & delete all
                        handleRecipesDeleted(json);
                        break;
                    case "subscription_confirmed":
                        System.out.println("Subscribed to: " + json.get("component").getAsString());
                        break;
                    case "unsubscription_confirmed":
                        System.out.println("Unsubscribed from: " + json.get("component").getAsString());
                        break;
                }
            } catch (Exception e) {
                System.err.println("Error processing message: " + e.getMessage());
            }
        });

        webSocket.request(1);
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }

    public class ClientConfigHolder {
        private static final ClientConfig instance = new ClientConfig();
        public static ClientConfig getInstance() { return instance; }
        private ClientConfigHolder() {} // private constructor
    }



    private void handleRecipesDeleted(JsonObject message) {
        if (!message.has("data")) return;

        JsonArray deletedArray = message.getAsJsonArray("data");
        StringBuilder deletedFavs = new StringBuilder();

        for (int i = 0; i < deletedArray.size(); i++) {
            JsonObject obj = deletedArray.get(i).getAsJsonObject();
            long id = obj.get("id").getAsLong();

            if (ClientConfigHolder.getInstance().isFavorite(id)) {
                String title = obj.get("title").getAsString();
                if (deletedFavs.length() > 0) deletedFavs.append(", ");
                deletedFavs.append(title);

                ClientConfigHolder.getInstance().removeFavorite(id);
            }
        }

        if (deletedFavs.length() > 0) {
            final String alertText = deletedFavs.toString();
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Favorites Deleted");
                alert.setHeaderText(null);
                alert.setContentText("Oops! Recipe(s) " + alertText + " from your favourites got deleted");
                alert.showAndWait();
            });
        }
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        System.out.println("Connection closed");
        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        System.err.println("WebSocket error: " + error.getMessage());
    }

    // Subscribe to a component
    public void subscribe(String component, Consumer<JsonObject> callback) {
        // always register callback, even if not connected yet
        componentCallbacks.put(component, callback);

        if (!isConnected()) {
            // queue it and send once onOpen happens
            pendingSubscriptions.add(component);
            System.out.println("Queued subscription (not connected yet): " + component);
            return;
        }

        JsonObject subscription = new JsonObject();
        subscription.addProperty("type", "subscribe");
        subscription.addProperty("component", component);

        sendMessage(subscription);
        System.out.println("Subscribed to: " + component);
    }


    // Unsubscribe from a component
    public void unsubscribe(String component) {
        componentCallbacks.remove(component);
        pendingSubscriptions.remove(component);

        if (!isConnected()) {
            System.out.println("Unsubscribed locally (not connected yet): " + component);
            return;
        }

        JsonObject unsubscribe = new JsonObject();
        unsubscribe.addProperty("type", "unsubscribe");
        unsubscribe.addProperty("component", component);

        sendMessage(unsubscribe);
        System.out.println("Unsubscribed from: " + component);
    }

    // Check if subscribed to a component
    public boolean isSubscribed(String component) {
        return componentCallbacks.containsKey(component);
    }

    // Handle incoming messages
    private void handleRecipeListUpdate(JsonObject message) {
        Consumer<JsonObject> callback = componentCallbacks.get("list");
        if (callback != null) {
            callback.accept(message.getAsJsonObject("data"));
        }
    }

    private void handleIngredientsUpdate(JsonObject message) {
        Consumer<JsonObject> callback = componentCallbacks.get("ingredients");
        if (callback != null) {
            callback.accept(message.getAsJsonObject("data"));
        }
    }

    private void handleStepsUpdate(JsonObject message) {
        Consumer<JsonObject> callback = componentCallbacks.get("steps");
        if (callback != null) {
            callback.accept(message.getAsJsonObject("data"));
        }
    }
    // Send a message to the server
    private void sendMessage(JsonObject message) {
        if (isConnected()) {
            webSocket.sendText(gson.toJson(message), true);
        }
    }
    // Check connection status
    public boolean isConnected() {
        return webSocket != null && !webSocket.isOutputClosed();
    }
}
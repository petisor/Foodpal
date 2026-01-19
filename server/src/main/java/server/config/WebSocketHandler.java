package server.config;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.google.gson.*;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class WebSocketHandler extends TextWebSocketHandler {
    private final Map<String, Set<WebSocketSession>> componentSubscribers = new ConcurrentHashMap<>();
    private final Gson gson = new Gson();
    private final JsonParser jsonParser = new JsonParser();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("WebSocket client connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();

        try {
            JsonObject json = jsonParser.parse(payload).getAsJsonObject();
            String type = json.get("type").getAsString();

            if ("subscribe".equals(type)) {
                handleSubscription(session, json);
            } else if ("unsubscribe".equals(type)) {
                handleUnsubscribe(session, json);
            }

        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
    }
    //method for subscribing
    private void handleSubscription(WebSocketSession session, JsonObject json) {
        String component = json.get("component").getAsString();

        componentSubscribers.computeIfAbsent(component, k -> new CopyOnWriteArraySet<>()).add(session);

        System.out.println("Session " + session.getId() + " subscribed to: " + component);

        // Send confirmation
        JsonObject response = new JsonObject();
        response.addProperty("type", "subscription_confirmed");
        response.addProperty("component", component);

        sendToSession(session, response);
    }
    //method for unsubscribing
    private void handleUnsubscribe(WebSocketSession session, JsonObject json) {
        String component = json.get("component").getAsString();

        Set<WebSocketSession> sessions = componentSubscribers.get(component);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                componentSubscribers.remove(component);
            }
            System.out.println("Session " + session.getId() + " unsubscribed from: " + component);

            // Send confirmation
            JsonObject response = new JsonObject();
            response.addProperty("type", "unsubscription_confirmed");
            response.addProperty("component", component);
            sendToSession(session, response);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        // Remove session from all components
        for (Map.Entry<String, Set<WebSocketSession>> entry : componentSubscribers.entrySet()) {
            entry.getValue().remove(session);
        }
        componentSubscribers.entrySet().removeIf(entry -> entry.getValue().isEmpty());

        System.out.println("WebSocket client disconnected: " + session.getId());
    }

    // Simple broadcast for seeing what you broadcast
    public void broadcastRecipeList(JsonObject recipeList) {
        broadcastToComponent("list", "recipe_list", recipeList);
    }
    // Simple broadcast for seeing what you broadcast
    public void broadcastIngredients(String recipeId, JsonObject ingredients) {
        JsonObject message = new JsonObject();
        message.addProperty("recipeId", recipeId);
        message.add("data", ingredients);
        broadcastToComponent("ingredients", "ingredients_update", message);
    }
    // Simple broadcast for seeing what you broadcast
    public void broadcastSteps(String recipeId, JsonObject steps) {
        JsonObject message = new JsonObject();
        message.addProperty("recipeId", recipeId);
        message.add("data", steps);
        broadcastToComponent("steps", "steps_update", message);
    }
    //actual broadcast method for updates
    private void broadcastToComponent(String component, String updateType, JsonObject data) {
        Set<WebSocketSession> sessions = componentSubscribers.get(component);
        if (sessions != null && !sessions.isEmpty()) {
            JsonObject message = new JsonObject();
            message.addProperty("type", updateType);
            message.add("data", data);

            for (WebSocketSession session : sessions) {
                sendToSession(session, message);
            }
            System.out.println("Broadcasted " + updateType + " to " + sessions.size() +
                    " subscribers of component: " + component);
        } else {
            System.out.println("No subscribers for component: " + component);
        }
    }

    private void sendToSession(WebSocketSession session, JsonObject message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(gson.toJson(message)));
            }
        } catch (IOException e) {
            System.err.println("Failed to send message: " + e.getMessage());
        }
    }
}
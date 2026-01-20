package server.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WebSocketHandlerTest {

    @Mock private WebSocketSession session1, session2;
    private final JsonParser parser = new JsonParser();
    private final WebSocketHandler handler = new WebSocketHandler();

    @Test void testSubscribe() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));

        verify(session1).sendMessage(argThat(msg ->
                parser.parse((String) msg.getPayload()).getAsJsonObject()
                        .get("type").getAsString().equals("subscription_confirmed")));
    }

    @Test void testUnsubscribe() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));
        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"unsubscribe\",\"component\":\"list\"}"));

        verify(session1, times(2)).sendMessage(any(TextMessage.class));
    }

    @Test void testBroadcastRecipeList() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);
        when(session2.getId()).thenReturn("s2");
        when(session2.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));
        handler.handleTextMessage(session2,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));

        reset(session1, session2);
        when(session1.isOpen()).thenReturn(true);
        when(session2.isOpen()).thenReturn(true);

        JsonObject recipe = new JsonObject();
        recipe.addProperty("title", "Pizza");
        handler.broadcastRecipeList(recipe);

        verify(session1).sendMessage(argThat(msg ->
                parser.parse((String) msg.getPayload()).getAsJsonObject()
                        .get("type").getAsString().equals("recipe_list")));
        verify(session2).sendMessage(any(TextMessage.class));
    }

    @Test void testBroadcastIngredients() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"ingredients\"}"));

        reset(session1);
        when(session1.isOpen()).thenReturn(true);

        JsonObject ing = new JsonObject();
        ing.addProperty("name", "Flour");
        handler.broadcastIngredients(ing);

        verify(session1).sendMessage(argThat(msg ->
                parser.parse((String) msg.getPayload()).getAsJsonObject()
                        .get("type").getAsString().equals("ingredients_update")));
    }

    @Test void testBroadcastSteps() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"steps\"}"));

        reset(session1);
        when(session1.isOpen()).thenReturn(true);

        JsonObject step = new JsonObject();
        step.addProperty("desc", "Mix");
        handler.broadcastSteps(step);

        verify(session1).sendMessage(argThat(msg ->
                parser.parse((String) msg.getPayload()).getAsJsonObject()
                        .get("type").getAsString().equals("steps_update")));
    }

    @Test void testConnectionClosedRemovesSession() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);
        when(session2.getId()).thenReturn("s2");
        when(session2.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));
        handler.handleTextMessage(session2,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));

        handler.afterConnectionClosed(session1, null);

        reset(session1, session2);
        when(session2.isOpen()).thenReturn(true);

        handler.broadcastRecipeList(new JsonObject());

        verify(session1, never()).sendMessage(any(TextMessage.class));
        verify(session2).sendMessage(any(TextMessage.class));
    }

    @Test void testNoSubscribersBroadcast() {
        JsonObject data = new JsonObject();
        data.addProperty("test", "value");

        assertDoesNotThrow(() -> handler.broadcastRecipeList(data));
        assertDoesNotThrow(() -> handler.broadcastIngredients(data));
        assertDoesNotThrow(() -> handler.broadcastSteps(data));
    }

    @Test void testMultipleComponents() throws IOException {
        when(session1.getId()).thenReturn("s1");
        when(session1.isOpen()).thenReturn(true);

        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"list\"}"));
        handler.handleTextMessage(session1,
                new TextMessage("{\"type\":\"subscribe\",\"component\":\"ingredients\"}"));

        verify(session1, times(2)).sendMessage(any(TextMessage.class));
    }
}
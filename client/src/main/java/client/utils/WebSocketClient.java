package client.utils;
import javafx.application.Platform;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.function.Consumer;

public class WebSocketClient implements WebSocket.Listener {
    private WebSocket webSocket;
    private Consumer<String> onMessage;

    public void connect(String url, Consumer<String> onMessage) {
        this.onMessage = onMessage;
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(url), this);
    }

    @Override public void onOpen(WebSocket webSocket) {
        this.webSocket = webSocket;
        webSocket.request(1);
        System.out.println("WebSocket connected");
    }

    @Override public java.util.concurrent.CompletionStage<?> onText(
            WebSocket webSocket, CharSequence data, boolean last) {
        Platform.runLater(() -> onMessage.accept(data.toString()));
        webSocket.request(1);
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }

    public void disconnect() {
        if (webSocket != null) webSocket.sendClose(1000, "Done");
    }
}
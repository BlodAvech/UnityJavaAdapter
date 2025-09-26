package org.example;

import org.springframework.web.socket.WebSocketSession;

public class ConnectionManager {
    private final UnityWebSocketHandler unityHandler;

    public ConnectionManager(UnityWebSocketHandler unityHandler) {
        this.unityHandler = unityHandler;
    }

    public WebSocketSession getValidSession() throws Exception {
        WebSocketSession session = unityHandler.getSession();
        if (session == null || !session.isOpen()) {
            throw new IllegalStateException("Сессия неактивна");
        }
        return session;
    }

    public void handleConnectionError(WebSocketSession session, Exception e) {
        System.out.println("Ошибка отправки: " + e.getMessage());
        System.out.println("Соединение потеряно, ожидание переподключения...");

        if (unityHandler.getSession() == session) {
            unityHandler.closeSession();
        }
    }
}
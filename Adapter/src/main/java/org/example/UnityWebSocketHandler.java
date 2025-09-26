package org.example;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.List;
import java.util.ArrayList;

@Component
public class UnityWebSocketHandler extends TextWebSocketHandler {

    private WebSocketSession session;
    private Gson gson = new Gson();
    private List<UnityObject> objectList = new ArrayList<>();

    public WebSocketSession getSession() {
        return session;
    }

    public boolean isConnected() {
        return session != null && session.isOpen();
    }

    public List<UnityObject> getObjectList() {
        return new ArrayList<>(objectList);
    }

    public void clearObjectList() {
        objectList.clear();
    }

    public void closeSession() {
        if (session != null && session.isOpen()) {
            try {
                session.close();
            } catch (Exception e) {
                System.out.println("Error closing session: " + e.getMessage());
            }
        }
        this.session = null;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Unity connected: " + session.getId());
        this.session = session;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        System.out.println("Unity disconnected: " + session.getId());
        this.session = null;
        objectList.clear();
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println("Received message from Unity: " + payload);

        try {
            JsonObject json = gson.fromJson(payload, JsonObject.class);

            if (json.has("command")) {
                String command = json.get("command").getAsString();

                switch (command) {
                    case "objectList":
                        handleObjectList(json);
                        break;
                    case "objectData":
                        handleObjectData(json);
                        break;
                    default:
                        // Обработка ответов с success/error
                        if (json.has("success")) {
                            boolean success = json.get("success").getAsBoolean();
                            if (success) {
                                if (json.has("id")) {
                                    System.out.println("Операция выполнена успешно. ID: " + json.get("id").getAsInt());
                                } else {
                                    System.out.println("Операция выполнена успешно");
                                }
                            } else if (json.has("error")) {
                                System.out.println("Ошибка: " + json.get("error").getAsString());
                            }
                        }
                        break;
                }
            } else if (json.has("success")) {
                // Обработка простых ответов
                boolean success = json.get("success").getAsBoolean();
                if (success) {
                    System.out.println("Операция выполнена успешно");
                } else if (json.has("error")) {
                    System.out.println("Ошибка: " + json.get("error").getAsString());
                }
            }
        } catch (Exception e) {
            System.out.println("Error parsing message: " + e.getMessage());
        }
    }

    private void handleObjectList(JsonObject json) {
        objectList.clear();

        if (json.has("objects") && json.get("objects").isJsonArray()) {
            JsonArray objectsArray = json.get("objects").getAsJsonArray();

            for (JsonElement element : objectsArray) {
                if (element.isJsonObject()) {
                    JsonObject obj = element.getAsJsonObject();
                    UnityObject unityObject = new UnityObject();

                    if (obj.has("id")) {
                        unityObject.setId(obj.get("id").getAsInt());
                    }
                    if (obj.has("name")) {
                        unityObject.setName(obj.get("name").getAsString());
                    }
                    if (obj.has("type")) {
                        unityObject.setType(obj.get("type").getAsString());
                    }

                    objectList.add(unityObject);
                }
            }

            System.out.println("\n=== Список объектов в Unity ===");
            if (objectList.isEmpty()) {
                System.out.println("Нет объектов");
            } else {
                for (UnityObject obj : objectList) {
                    System.out.println("ID: " + obj.getId() + " | Имя: " + obj.getName() + " | Тип: " + obj.getType());
                }
            }
            System.out.println("===============================");
        }
    }

    private void handleObjectData(JsonObject json) {
        System.out.println("\n=== Данные объекта ===");

        if (json.has("id")) {
            System.out.println("ID: " + json.get("id").getAsInt());
        }
        if (json.has("name")) {
            System.out.println("Имя: " + json.get("name").getAsString());
        }
        if (json.has("type")) {
            System.out.println("Тип: " + json.get("type").getAsString());
        }
        if (json.has("data")) {
            JsonObject data = json.get("data").getAsJsonObject();
            System.out.println("Дополнительные данные: " + data.toString());
        }

        System.out.println("======================");
    }
}
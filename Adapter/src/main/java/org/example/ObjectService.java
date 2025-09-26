package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.Scanner;

public class ObjectService {
    private final UnityWebSocketHandler unityHandler;
    private final ObjectBuilder objectBuilder;
    private final Gson gson;
    private final ConnectionManager connectionManager;

    public ObjectService(UnityWebSocketHandler unityHandler, ObjectBuilder objectBuilder) {
        this.unityHandler = unityHandler;
        this.objectBuilder = objectBuilder;
        this.gson = new Gson();
        this.connectionManager = new ConnectionManager(unityHandler);
    }

    public void createObject(Scanner scanner) throws Exception {
        UnityObject object = objectBuilder.buildInteractive(scanner);
        if (object == null) return;

        // Формируем правильный JSON для createobject
        JsonObject message = new JsonObject();
        message.addProperty("command", "createobject");

        JsonObject data = new JsonObject();
        if (object.getType() != null) data.addProperty("type", object.getType());
        if (object.getName() != null) data.addProperty("name", object.getName());
        if (object.getPosition() != null) {
            data.add("position", gson.toJsonTree(object.getPosition()));
        }
        if (object.getRotation() != null) {
            data.add("rotation", gson.toJsonTree(object.getRotation()));
        }
        if (object.getScale() != null) {
            data.add("scale", gson.toJsonTree(object.getScale()));
        }
        if (object.getColor() != null) data.addProperty("color", object.getColor());

        message.add("data", data);

        sendMessage(message, "Объект отправлен в Unity");
    }

    public void modifyObject(Scanner scanner) throws Exception {
        if (!ensureObjectsExist()) return;

        int objectId = InputValidator.getObjectId(scanner, "Введите ID объекта для модификации: ");
        if (!validateObjectExists(objectId)) return;

        UnityObject modifiedObject = objectBuilder.buildModifyInteractive(scanner, objectId);
        if (modifiedObject == null) return;

        // Формируем правильный JSON для modifyobject
        JsonObject message = new JsonObject();
        message.addProperty("command", "modifyobject");

        JsonObject data = new JsonObject();
        data.addProperty("id", objectId);
        if (modifiedObject.getType() != null) data.addProperty("type", modifiedObject.getType());
        if (modifiedObject.getName() != null) data.addProperty("name", modifiedObject.getName());
        if (modifiedObject.getPosition() != null) {
            data.add("position", gson.toJsonTree(modifiedObject.getPosition()));
        }
        if (modifiedObject.getRotation() != null) {
            data.add("rotation", gson.toJsonTree(modifiedObject.getRotation()));
        }
        if (modifiedObject.getScale() != null) {
            data.add("scale", gson.toJsonTree(modifiedObject.getScale()));
        }
        if (modifiedObject.getColor() != null) data.addProperty("color", modifiedObject.getColor());

        message.add("data", data);

        sendMessage(message, "Модификация объекта отправлена в Unity");
    }

    public void deleteObject(Scanner scanner) throws Exception {
        if (!ensureObjectsExist()) return;

        int objectId = InputValidator.getObjectId(scanner, "Введите ID объекта для удаления: ");
        if (!validateObjectExists(objectId)) return;

        // Формируем правильный JSON для deleteobject
        JsonObject message = new JsonObject();
        message.addProperty("command", "deleteobject");

        JsonObject data = new JsonObject();
        data.addProperty("id", objectId);
        message.add("data", data);

        sendMessage(message, "Запрос на удаление отправлен в Unity");
    }

    public void requestObjectList() throws Exception {
        // Формируем правильный JSON для getobjectlist
        JsonObject message = new JsonObject();
        message.addProperty("command", "getobjectlist");

        sendMessage(message, "Запрос списка объектов отправлен...");
    }

    public void getObjectData(Scanner scanner) throws Exception {
        if (!ensureObjectsExist()) return;

        int objectId = InputValidator.getObjectId(scanner, "Введите ID объекта для просмотра данных: ");

        // Формируем правильный JSON для getobject
        JsonObject message = new JsonObject();
        message.addProperty("command", "getobject");
        message.addProperty("id", objectId);

        sendMessage(message, "Запрос данных объекта отправлен...");
    }

    private boolean ensureObjectsExist() throws Exception {
        requestObjectList();
        Thread.sleep(1000);

        List<UnityObject> objects = unityHandler.getObjectList();
        if (objects.isEmpty()) {
            System.out.println("Нет объектов для операции");
            return false;
        }
        return true;
    }

    private boolean validateObjectExists(int objectId) {
        List<UnityObject> objects = unityHandler.getObjectList();
        boolean exists = objects.stream().anyMatch(obj -> obj.getId() == objectId);
        if (!exists) {
            System.out.println("Объект с ID " + objectId + " не найден");
        }
        return exists;
    }

    private void sendMessage(JsonObject message, String successMessage) throws Exception {
        WebSocketSession session = connectionManager.getValidSession();
        String json = gson.toJson(message);

        try {
            session.sendMessage(new TextMessage(json));
            System.out.println(successMessage);
            System.out.println("Отправленный JSON: " + json);
            Thread.sleep(500);
        } catch (Exception e) {
            connectionManager.handleConnectionError(session, e);
            throw e;
        }
    }
}
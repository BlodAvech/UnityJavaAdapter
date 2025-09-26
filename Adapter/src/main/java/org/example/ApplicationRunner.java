package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

@Component
public class ApplicationRunner {
    private final UnityWebSocketHandler unityHandler;
    private final ObjectBuilder objectBuilder;
    private final ObjectService objectService;
    private final MenuService menuService;
    private Scanner scanner;

    @Autowired
    public ApplicationRunner(UnityWebSocketHandler unityHandler, ObjectBuilder objectBuilder) {
        this.unityHandler = unityHandler;
        this.objectBuilder = objectBuilder;
        this.objectService = new ObjectService(unityHandler, objectBuilder);
        this.menuService = new MenuService();

        setupConsoleEncoding();
        initializeScanner();
    }

    public void run() {
        try {
            waitForConnection();
            mainLoop();
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
        } finally {
            closeResources();
        }
    }

    private void setupConsoleEncoding() {
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true, StandardCharsets.UTF_8));
        Locale.setDefault(new Locale("ru", "RU"));
    }

    private void initializeScanner() {
        this.scanner = new Scanner(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        this.scanner.useLocale(Locale.forLanguageTag("ru-RU"));
    }

    private void waitForConnection() throws InterruptedException {
        System.out.println("Ожидание WebSocket подключения...");
        while (!unityHandler.isConnected()) {
            Thread.sleep(1000);
        }
        System.out.println("Подключено к WebSocket: " + unityHandler.getSession().getId());
    }

    private void mainLoop() throws Exception {
        while (true) {
            ensureConnection();
            MenuOption option = menuService.displayMainMenu(scanner);

            if (option == MenuOption.EXIT) {
                break;
            }

            handleMenuOption(option);
        }
    }

    private void ensureConnection() throws InterruptedException {
        if (!unityHandler.isConnected()) {
            System.out.println("WebSocket отключен. Ожидание переподключения...");
            while (!unityHandler.isConnected()) {
                Thread.sleep(1000);
            }
            System.out.println("Переподключено к WebSocket: " + unityHandler.getSession().getId());
        }
    }

    private void handleMenuOption(MenuOption option) throws Exception {
        switch (option) {
            case CREATE_OBJECT:
                objectService.createObject(scanner);
                break;
            case MODIFY_OBJECT:
                objectService.modifyObject(scanner);
                break;
            case DELETE_OBJECT:
                objectService.deleteObject(scanner);
                break;
            case LIST_OBJECTS:
                objectService.requestObjectList();
                break;
            case GET_OBJECT_DATA:
                objectService.getObjectData(scanner);
                break;
            case EXIT:
                break;
        }
    }

    private void closeResources() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
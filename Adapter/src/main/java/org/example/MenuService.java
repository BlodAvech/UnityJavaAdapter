package org.example;

import java.util.Scanner;

public class MenuService {

    public MenuOption displayMainMenu(Scanner scanner) {
        System.out.println("\n=== Главное меню ===");
        System.out.println("1. Создать объект");
        System.out.println("2. Модифицировать объект");
        System.out.println("3. Удалить объект");
        System.out.println("4. Показать список объектов");
        System.out.println("5. Получить данные объекта");
        System.out.println("6. Выход");
        System.out.print("Выберите опцию: ");

        int choice = InputValidator.getIntInput(scanner, 1, 6);
        return MenuOption.fromValue(choice);
    }
}

enum MenuOption {
    CREATE_OBJECT(1),
    MODIFY_OBJECT(2),
    DELETE_OBJECT(3),
    LIST_OBJECTS(4),
    GET_OBJECT_DATA(5),
    EXIT(6);

    private final int value;

    MenuOption(int value) {
        this.value = value;
    }

    public static MenuOption fromValue(int value) {
        for (MenuOption option : values()) {
            if (option.value == value) {
                return option;
            }
        }
        throw new IllegalArgumentException("Invalid menu option: " + value);
    }
}
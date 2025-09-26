package org.example;

import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class ObjectBuilder {
    private final UnityObjectBuilder builder;

    public ObjectBuilder() {
        this.builder = new UnityObjectBuilder();
    }

    public UnityObject buildInteractive(Scanner scanner) {
        System.out.println("\n=== Создание объекта ===");
        return buildObject(scanner, false);
    }

    public UnityObject buildModifyInteractive(Scanner scanner, int objectId) {
        System.out.println("\n=== Модификация объекта ===");
        System.out.println("ID объекта: " + objectId);
        builder.setId(objectId);
        return buildObject(scanner, true);
    }

    private UnityObject buildObject(Scanner scanner, boolean isModification) {
        ObjectBuildMenu menu = new ObjectBuildMenu(scanner, builder, isModification);
        return menu.build();
    }
}

class UnityObjectBuilder {
    private Integer id;
    private String type;
    private String name;
    private float[] position = new float[3];
    private float[] rotation = new float[3];
    private float[] scale = new float[]{1.0f, 1.0f, 1.0f};
    private String color;

    public UnityObjectBuilder setId(Integer id) {
        this.id = id;
        return this;
    }

    public UnityObjectBuilder setType(String type) {
        this.type = type;
        return this;
    }

    public UnityObjectBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public UnityObjectBuilder setPosition(float x, float y, float z) {
        this.position[0] = x;
        this.position[1] = y;
        this.position[2] = z;
        return this;
    }

    public UnityObjectBuilder setRotation(float x, float y, float z) {
        this.rotation[0] = x;
        this.rotation[1] = y;
        this.rotation[2] = z;
        return this;
    }

    public UnityObjectBuilder setScale(float x, float y, float z) {
        this.scale[0] = x;
        this.scale[1] = y;
        this.scale[2] = z;
        return this;
    }

    public UnityObjectBuilder setColor(String color) {
        this.color = color;
        return this;
    }

    public UnityObject build() {
        UnityObject obj = new UnityObject(type, name, position, rotation, scale, color);
        obj.setId(id);
        return obj;
    }

    public String getType() { return type; }
    public String getName() { return name; }
    public float[] getPosition() { return position.clone(); }
    public float[] getRotation() { return rotation.clone(); }
    public float[] getScale() { return scale.clone(); }
    public String getColor() { return color; }
}

class ObjectBuildMenu {
    private final Scanner scanner;
    private final UnityObjectBuilder builder;
    private final boolean isModification;

    public ObjectBuildMenu(Scanner scanner, UnityObjectBuilder builder, boolean isModification) {
        this.scanner = scanner;
        this.builder = builder;
        this.isModification = isModification;
    }

    public UnityObject build() {
        boolean building = true;

        while (building) {
            displayMenu();
            int choice = InputValidator.getIntInput(scanner, 1, 8);

            if (choice == 7) {
                building = false;
            } else if (choice == 8) {
                System.out.println("Операция отменена");
                return null;
            } else {
                handleMenuChoice(choice);
            }
        }

        return builder.build();
    }

    private void displayMenu() {
        System.out.println("\nВыберите параметры для " + (isModification ? "изменения" : "установки") + " (введите цифру):");
        System.out.println("1. Тип объекта: " + getDisplayValue(builder.getType()));
        System.out.println("2. Имя объекта: " + getDisplayValue(builder.getName()));
        System.out.println("3. Позиция: " + formatArray(builder.getPosition()));
        System.out.println("4. Поворот: " + formatArray(builder.getRotation()));
        System.out.println("5. Масштаб: " + formatArray(builder.getScale()));
        System.out.println("6. Цвет: " + getDisplayValue(builder.getColor()));
        System.out.println("7." + (isModification ? "Применить изменения" : "Создать объект"));
        System.out.println("8. Отмена");
        System.out.print("Выберите опцию: ");
    }

    private String getDisplayValue(String value) {
        return value != null ? value : (isModification ? "не изменять" : "не установлен");
    }

    private String formatArray(float[] array) {
        if (array == null) return getDisplayValue(null);
        return String.format("[%.2f, %.2f, %.2f]", array[0], array[1], array[2]);
    }

    private void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                setType();
                break;
            case 2:
                setName();
                break;
            case 3:
                setPosition();
                break;
            case 4:
                setRotation();
                break;
            case 5:
                setScale();
                break;
            case 6:
                setColor();
                break;
        }
    }

    private void setType() {
        String type = InputValidator.getStringInput(scanner, "Введите тип объекта: ");
        builder.setType(type);
        System.out.println("Тип установлен: " + type);
    }

    private void setName() {
        String name = InputValidator.getStringInput(scanner, "Введите имя объекта: ");
        builder.setName(name);
        System.out.println("Имя установлено: " + name);
    }

    private void setPosition() {
        System.out.println("Введите позицию (x y z через пробел): ");
        float x = InputValidator.getFloatInput(scanner, "X: ");
        float y = InputValidator.getFloatInput(scanner, "Y: ");
        float z = InputValidator.getFloatInput(scanner, "Z: ");
        builder.setPosition(x, y, z);
        System.out.println("Позиция установлена: " + formatArray(builder.getPosition()));
    }

    private void setRotation() {
        System.out.println("Введите поворот (x y z через пробел в градусах): ");
        float x = InputValidator.getFloatInput(scanner, "X: ");
        float y = InputValidator.getFloatInput(scanner, "Y: ");
        float z = InputValidator.getFloatInput(scanner, "Z: ");
        builder.setRotation(x, y, z);
        System.out.println("Поворот установлен: " + formatArray(builder.getRotation()));
    }

    private void setScale() {
        System.out.println("Введите масштаб (x y z через пробел): ");
        float x = InputValidator.getFloatInput(scanner, "X: ");
        float y = InputValidator.getFloatInput(scanner, "Y: ");
        float z = InputValidator.getFloatInput(scanner, "Z: ");
        builder.setScale(x, y, z);
        System.out.println("Масштаб установлен: " + formatArray(builder.getScale()));
    }

    private void setColor() {
        String color = InputValidator.getStringInput(scanner, "Введите цвет (hex или название): ");
        builder.setColor(color);
        System.out.println("Цвет установлен: " + color);
    }
}
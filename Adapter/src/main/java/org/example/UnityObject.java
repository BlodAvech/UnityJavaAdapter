package org.example;

public class UnityObject {
    private String command;
    private Integer id;
    private String type;
    private String name;
    private float[] position;
    private float[] rotation;
    private float[] scale;
    private String color;

    private Integer objectId;

    public UnityObject() {}

    public UnityObject(String type, String name, float[] position, float[] rotation, float[] scale, String color) {
        this.type = type;
        this.name = name;
        this.position = position;
        this.rotation = rotation;
        this.scale = scale;
        this.color = color;
    }

    public String getCommand() { return command; }
    public void setCommand(String command) { this.command = command; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public float[] getPosition() { return position; }
    public void setPosition(float[] position) { this.position = position; }

    public float[] getRotation() { return rotation; }
    public void setRotation(float[] rotation) { this.rotation = rotation; }

    public float[] getScale() { return scale; }
    public void setScale(float[] scale) { this.scale = scale; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Integer getObjectId() { return objectId; }
    public void setObjectId(Integer objectId) { this.objectId = objectId; }
}
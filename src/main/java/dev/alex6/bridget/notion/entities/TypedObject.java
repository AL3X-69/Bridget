package dev.alex6.bridget.notion.entities;

public abstract class TypedObject {
    private String type;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

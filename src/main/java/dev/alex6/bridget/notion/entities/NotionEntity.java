package dev.alex6.bridget.notion.entities;

public abstract class NotionEntity {
    private String object;

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }
}

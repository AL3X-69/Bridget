package dev.alex6.bridget.notion.entities.properties;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.alex6.bridget.notion.entities.Color;

public class SelectOption {
    private Color color;
    private String id;
    private String name;

    @JsonIgnore
    public Color getColor() {
        return color;
    }

    @JsonProperty
    public void setColor(Color color) {
        this.color = color;
    }

    @JsonIgnore
    public String getId() {
        return id;
    }

    @JsonProperty
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

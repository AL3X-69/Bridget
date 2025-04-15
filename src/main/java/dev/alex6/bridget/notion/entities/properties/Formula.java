package dev.alex6.bridget.notion.entities.properties;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Formula {
    private ValueType type;
    @JsonProperty("Boolean")
    private Boolean aBoolean;
    private LocalDateTime date;
    private float number;
    private String string;

    public ValueType getType() {
        return type;
    }

    public void setType(ValueType type) {
        this.type = type;
    }

    public Boolean isaBoolean() {
        return aBoolean;
    }

    public void setaBoolean(Boolean aBoolean) {
        this.aBoolean = aBoolean;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public float getNumber() {
        return number;
    }

    public void setNumber(float number) {
        this.number = number;
    }

    public String getString() {
        return string;
    }

    public void setString(String string) {
        this.string = string;
    }

    public enum ValueType {
        BOOLEAN,
        DATE,
        NUMBER,
        STRING
    }
}

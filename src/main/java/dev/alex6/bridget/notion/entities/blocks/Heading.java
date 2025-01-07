package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.ExtendedColor;

import java.util.List;

public class Heading {
    private List<RichText> richText;
    private ExtendedColor color;
    private Boolean isToggleable;

    public List<RichText> getRichText() {
        return richText;
    }

    public void setRichText(List<RichText> richText) {
        this.richText = richText;
    }

    public ExtendedColor getColor() {
        return color;
    }

    public void setColor(ExtendedColor color) {
        this.color = color;
    }

    public Boolean isToggleable() {
        return isToggleable;
    }

    public void setToggleable(Boolean toggleable) {
        isToggleable = toggleable;
    }
}

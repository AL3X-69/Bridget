package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.EmojiFileUnion;
import dev.alex6.bridget.notion.entities.ExtendedColor;

import java.util.List;

public class Callout {
    private List<RichText> richText;
    private EmojiFileUnion icon;
    private ExtendedColor color;

    public List<RichText> getRichText() {
        return richText;
    }

    public void setRichText(List<RichText> richText) {
        this.richText = richText;
    }

    public EmojiFileUnion getIcon() {
        return icon;
    }

    public void setIcon(EmojiFileUnion icon) {
        this.icon = icon;
    }

    public ExtendedColor getColor() {
        return color;
    }

    public void setColor(ExtendedColor color) {
        this.color = color;
    }
}

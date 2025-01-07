package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.Block;
import dev.alex6.bridget.notion.entities.ExtendedColor;

import java.util.List;

// Placeholder for BulletedListItem, NumberedListItem, Paragraph, Quote and ToggleBlocks
public class ColoredRichTextBlock {
    private List<RichText> richText;
    private ExtendedColor color;
    private List<Block> children;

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

    public List<Block> getChildren() {
        return children;
    }

    public void setChildren(List<Block> children) {
        this.children = children;
    }
}

package dev.alex6.bridget.notion.entities;

import dev.alex6.bridget.notion.entities.blocks.RichText;

import java.util.List;

public class Database extends Page {
    private List<RichText> title;
    private List<RichText> description;
    private Boolean isInline;

    public List<RichText> getTitle() {
        return title;
    }

    public void setTitle(List<RichText> title) {
        this.title = title;
    }

    public List<RichText> getDescription() {
        return description;
    }

    public void setDescription(List<RichText> description) {
        this.description = description;
    }

    public Boolean isInline() {
        return isInline;
    }

    public void setInline(Boolean inline) {
        isInline = inline;
    }
}

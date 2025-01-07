package dev.alex6.bridget.notion.entities.blocks;

import java.util.List;

public class Code {
    private List<RichText.Text> caption;
    private List<RichText.Text> richText;
    private String language;

    public List<RichText.Text> getCaption() {
        return caption;
    }

    public void setCaption(List<RichText.Text> caption) {
        this.caption = caption;
    }

    public List<RichText.Text> getRichText() {
        return richText;
    }

    public void setRichText(List<RichText.Text> richText) {
        this.richText = richText;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}

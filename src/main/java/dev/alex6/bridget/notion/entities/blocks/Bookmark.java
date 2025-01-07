package dev.alex6.bridget.notion.entities.blocks;

import java.util.List;

public class Bookmark {
    private List<RichText.Text> caption;
    private String url;

    public List<RichText.Text> getCaption() {
        return caption;
    }

    public void setCaption(List<RichText.Text> caption) {
        this.caption = caption;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}

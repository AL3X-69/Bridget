package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.FileUnion;

import java.util.List;

public class FileBase extends FileUnion {
    private List<RichText> caption;

    public List<RichText> getCaption() {
        return caption;
    }

    public void setCaption(List<RichText> caption) {
        this.caption = caption;
    }
}

package dev.alex6.bridget.notion.entities.blocks;

public class ToDo extends ColoredRichTextBlock{
    private Boolean checked;

    public Boolean isChecked() {
        return checked;
    }

    public void setChecked(Boolean checked) {
        this.checked = checked;
    }
}

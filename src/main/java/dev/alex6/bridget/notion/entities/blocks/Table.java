package dev.alex6.bridget.notion.entities.blocks;

public class Table {
    private int tableWidth;
    private Boolean hasColumnHeader;
    private Boolean hasRowHeader;

    public int getTableWidth() {
        return tableWidth;
    }

    public void setTableWidth(int tableWidth) {
        this.tableWidth = tableWidth;
    }

    public Boolean isHasColumnHeader() {
        return hasColumnHeader;
    }

    public void setHasColumnHeader(Boolean hasColumnHeader) {
        this.hasColumnHeader = hasColumnHeader;
    }

    public Boolean isHasRowHeader() {
        return hasRowHeader;
    }

    public void setHasRowHeader(Boolean hasRowHeader) {
        this.hasRowHeader = hasRowHeader;
    }
}

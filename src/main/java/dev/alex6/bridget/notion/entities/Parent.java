package dev.alex6.bridget.notion.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jetbrains.annotations.NotNull;

public class Parent {
    private ParentType type;
    private String databaseId;
    private String pageId;
    private Boolean workspace;
    private String blockId;

    @JsonIgnore
    public ParentType getType() {
        return type;
    }

    @JsonProperty
    public void setType(ParentType type) {
        this.type = type;
    }

    public String getDatabaseId() {
        return databaseId;
    }

    public void setDatabaseId(String databaseId) {
        this.databaseId = databaseId;
    }

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    public Boolean isWorkspace() {
        return workspace;
    }

    public void setWorkspace(Boolean workspace) {
        this.workspace = workspace;
    }

    public String getBlockId() {
        return blockId;
    }

    public void setBlockId(String blockId) {
        this.blockId = blockId;
    }

    public enum ParentType {
        DATABASE_ID,
        PAGE_ID,
        WORKSPACE,
        BLOCK_ID
    }

    public static @NotNull Parent page(String id) {
        Parent parent = new Parent();
        parent.setPageId(id);
        parent.setType(ParentType.PAGE_ID);
        return parent;
    }
}

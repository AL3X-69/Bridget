package dev.alex6.bridget.notion.entities;

import java.time.LocalDateTime;
import java.util.Map;

public class Page extends NotionEntity {
    private String id;
    private LocalDateTime createdTime;
    private User createdBy;
    private LocalDateTime lastEditedTime;
    private User lastEditedBy;
    private Boolean archived;
    private Boolean inTrash;
    private EmojiFileUnion icon;
    private FileUnion cover;
    private Map<String, PageProperty> properties;
    private Parent parent;
    private String url;
    private String publicUrl;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getLastEditedTime() {
        return lastEditedTime;
    }

    public void setLastEditedTime(LocalDateTime lastEditedTime) {
        this.lastEditedTime = lastEditedTime;
    }

    public User getLastEditedBy() {
        return lastEditedBy;
    }

    public void setLastEditedBy(User lastEditedBy) {
        this.lastEditedBy = lastEditedBy;
    }

    public Boolean isArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public Boolean isInTrash() {
        return inTrash;
    }

    public void setInTrash(Boolean inTrash) {
        this.inTrash = inTrash;
    }

    public EmojiFileUnion getIcon() {
        return icon;
    }

    public void setIcon(EmojiFileUnion icon) {
        this.icon = icon;
    }

    public FileUnion getCover() {
        return cover;
    }

    public void setCover(FileUnion cover) {
        this.cover = cover;
    }

    public Map<String, PageProperty> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, PageProperty> properties) {
        this.properties = properties;
    }

    public Parent getParent() {
        return parent;
    }

    public void setParent(Parent parent) {
        this.parent = parent;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }
}

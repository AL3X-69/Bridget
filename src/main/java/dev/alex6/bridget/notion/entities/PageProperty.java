package dev.alex6.bridget.notion.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.alex6.bridget.notion.entities.blocks.RichText;
import dev.alex6.bridget.notion.entities.properties.*;

import java.time.LocalDateTime;
import java.util.List;

public class PageProperty {
    // For deserialization only
    private String id;
    private PropertyType type;

    // Optional fields
    private User createdBy;
    private LocalDateTime createdTime;
    private User lastEditedBy;
    private LocalDateTime lastEditedTime;
    private List<RichText> title;
    private List<RichText> richText;
    private Float number;
    private SelectOption select;
    private SelectOption status;
    private List<SelectOption> multiSelect;
    private NotionDate date;
    private Formula formula;
    private List<Relation> relations;
    //private Rollup rollup; // Weird property, TODO: impl
    private List<User> people;
    private List<FileUnion> files;
    private Boolean checkbox;
    private String url;
    private String email;
    private String phoneNumber;
    private UniqueID uniqueId;
    private Verification verification;

    // For deserialization only + optional fields
    private String name;
    private Boolean hasMore;

    @JsonIgnore
    public String getId() {
        return id;
    }

    @JsonProperty
    public void setId(String id) {
        this.id = id;
    }

    @JsonIgnore
    public PropertyType getType() {
        return type;
    }

    @JsonProperty
    public void setType(PropertyType type) {
        this.type = type;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public User getLastEditedBy() {
        return lastEditedBy;
    }

    public void setLastEditedBy(User lastEditedBy) {
        this.lastEditedBy = lastEditedBy;
    }

    public LocalDateTime getLastEditedTime() {
        return lastEditedTime;
    }

    public void setLastEditedTime(LocalDateTime lastEditedTime) {
        this.lastEditedTime = lastEditedTime;
    }

    public List<RichText> getTitle() {
        return title;
    }

    public void setTitle(List<RichText> title) {
        this.title = title;
    }

    public List<RichText> getRichText() {
        return richText;
    }

    public void setRichText(List<RichText> richText) {
        this.richText = richText;
    }

    public Float getNumber() {
        return number;
    }

    public void setNumber(Float number) {
        this.number = number;
    }

    public SelectOption getSelect() {
        return select;
    }

    public void setSelect(SelectOption select) {
        this.select = select;
    }

    public SelectOption getStatus() {
        return status;
    }

    public void setStatus(SelectOption status) {
        this.status = status;
    }

    public List<SelectOption> getMultiSelect() {
        return multiSelect;
    }

    public void setMultiSelect(List<SelectOption> multiSelect) {
        this.multiSelect = multiSelect;
    }

    public NotionDate getDate() {
        return date;
    }

    public void setDate(NotionDate date) {
        this.date = date;
    }

    public Formula getFormula() {
        return formula;
    }

    public void setFormula(Formula formula) {
        this.formula = formula;
    }

    public List<Relation> getRelations() {
        return relations;
    }

    public void setRelations(List<Relation> relations) {
        this.relations = relations;
    }

    public List<User> getPeople() {
        return people;
    }

    public void setPeople(List<User> people) {
        this.people = people;
    }

    public List<FileUnion> getFiles() {
        return files;
    }

    public void setFiles(List<FileUnion> files) {
        this.files = files;
    }

    public Boolean isCheckbox() {
        return checkbox;
    }

    public void setCheckbox(Boolean checkbox) {
        this.checkbox = checkbox;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public UniqueID getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(UniqueID uniqueId) {
        this.uniqueId = uniqueId;
    }

    public Verification getVerification() {
        return verification;
    }

    public void setVerification(Verification verification) {
        this.verification = verification;
    }

    @JsonIgnore
    public String getName() {
        return name;
    }

    @JsonProperty
    public void setName(String name) {
        this.name = name;
    }

    @JsonIgnore
    public Boolean isHasMore() {
        return hasMore;
    }

    @JsonProperty
    public void setHasMore(Boolean hasMore) {
        this.hasMore = hasMore;
    }

    public enum PropertyType {
        RICH_TEXT,
        NUMBER,
        SELECT,
        MULTI_SELECT,
        STATUS,
        DATE,
        FORMULA,
        RELATION,
        ROLLUP,
        TITLE,
        PEOPLE,
        FILES,
        CHECKBOX,
        URL,
        EMAIL,
        PHONE_NUMBER,
        CREATED_TIME,
        CREATED_BY,
        LAST_EDITED_TIME,
        LAST_EDITED_BY,
        UNIQUE_ID,
        VERIFICATION
    }

    public static class UniqueID {
        private int number;
        private String prefix;

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public String getPrefix() {
            return prefix;
        }

        public void setPrefix(String prefix) {
            this.prefix = prefix;
        }
    }
}

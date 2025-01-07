package dev.alex6.bridget.notion.entities;

import com.fasterxml.jackson.databind.JsonNode;
import dev.alex6.bridget.notion.entities.blocks.*;

import java.time.LocalDateTime;

public class Block extends NotionEntity {
    private String id;
    private Parent parent;
    private BlockType type;
    private LocalDateTime createdTime;
    private User createdBy;
    private LocalDateTime lastEditedTime;
    private User lastEditedBy;
    private Boolean archived;
    private Boolean inTrash;
    private Boolean hasChildren;
    // optional things
    private Bookmark bookmark;
    private JsonNode breadcrumb;
    private ColoredRichTextBlock bulletedListItem;
    private Callout callout;
    private Child childDatabase;
    private Child childPage;
    private Code code;
    private JsonNode column;
    private JsonNode columnList;
    private JsonNode divider;
    private Embed embed;
    private Equation equation;
    private File file;
    private Heading heading1;
    private Heading heading2;
    private Heading heading3;
    private FileUnion image;
    private LinkPreview linkPreview;
    private Mention mention;
    private ColoredRichTextBlock numberedListItem;
    private ColoredRichTextBlock paragraph;
    private FileBase pdf;
    private ColoredRichTextBlock quote;
    private SyncedBlock syncedBlock;
    private Table table;
    private TableOfContents tableOfContents;
    private ToDo toDo;
    private ColoredRichTextBlock toggle;
    private FileUnion video;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Parent getParent() {
        return parent;
    }

    public void setParent(Parent parent) {
        this.parent = parent;
    }

    public BlockType getType() {
        return type;
    }

    public void setType(BlockType type) {
        this.type = type;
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

    public Boolean isHasChildren() {
        return hasChildren;
    }

    public void setHasChildren(Boolean hasChildren) {
        this.hasChildren = hasChildren;
    }

    public Bookmark getBookmark() {
        return bookmark;
    }

    public void setBookmark(Bookmark bookmark) {
        this.bookmark = bookmark;
    }

    public JsonNode getBreadcrumb() {
        return breadcrumb;
    }

    public void setBreadcrumb(JsonNode breadcrumb) {
        this.breadcrumb = breadcrumb;
    }

    public ColoredRichTextBlock getBulletedListItem() {
        return bulletedListItem;
    }

    public void setBulletedListItem(ColoredRichTextBlock bulletedListItem) {
        this.bulletedListItem = bulletedListItem;
    }

    public Callout getCallout() {
        return callout;
    }

    public void setCallout(Callout callout) {
        this.callout = callout;
    }

    public Child getChildDatabase() {
        return childDatabase;
    }

    public void setChildDatabase(Child childDatabase) {
        this.childDatabase = childDatabase;
    }

    public Child getChildPage() {
        return childPage;
    }

    public void setChildPage(Child childPage) {
        this.childPage = childPage;
    }

    public Code getCode() {
        return code;
    }

    public void setCode(Code code) {
        this.code = code;
    }

    public JsonNode getColumn() {
        return column;
    }

    public void setColumn(JsonNode column) {
        this.column = column;
    }

    public JsonNode getColumnList() {
        return columnList;
    }

    public void setColumnList(JsonNode columnList) {
        this.columnList = columnList;
    }

    public JsonNode getDivider() {
        return divider;
    }

    public void setDivider(JsonNode divider) {
        this.divider = divider;
    }

    public Embed getEmbed() {
        return embed;
    }

    public void setEmbed(Embed embed) {
        this.embed = embed;
    }

    public Equation getEquation() {
        return equation;
    }

    public void setEquation(Equation equation) {
        this.equation = equation;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public Heading getHeading1() {
        return heading1;
    }

    public void setHeading1(Heading heading1) {
        this.heading1 = heading1;
    }

    public Heading getHeading2() {
        return heading2;
    }

    public void setHeading2(Heading heading2) {
        this.heading2 = heading2;
    }

    public Heading getHeading3() {
        return heading3;
    }

    public void setHeading3(Heading heading3) {
        this.heading3 = heading3;
    }

    public FileUnion getImage() {
        return image;
    }

    public void setImage(FileUnion image) {
        this.image = image;
    }

    public LinkPreview getLinkPreview() {
        return linkPreview;
    }

    public void setLinkPreview(LinkPreview linkPreview) {
        this.linkPreview = linkPreview;
    }

    public Mention getMention() {
        return mention;
    }

    public void setMention(Mention mention) {
        this.mention = mention;
    }

    public ColoredRichTextBlock getNumberedListItem() {
        return numberedListItem;
    }

    public void setNumberedListItem(ColoredRichTextBlock numberedListItem) {
        this.numberedListItem = numberedListItem;
    }

    public ColoredRichTextBlock getParagraph() {
        return paragraph;
    }

    public void setParagraph(ColoredRichTextBlock paragraph) {
        this.paragraph = paragraph;
    }

    public FileBase getPdf() {
        return pdf;
    }

    public void setPdf(FileBase pdf) {
        this.pdf = pdf;
    }

    public ColoredRichTextBlock getQuote() {
        return quote;
    }

    public void setQuote(ColoredRichTextBlock quote) {
        this.quote = quote;
    }

    public SyncedBlock getSyncedBlock() {
        return syncedBlock;
    }

    public void setSyncedBlock(SyncedBlock syncedBlock) {
        this.syncedBlock = syncedBlock;
    }

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        this.table = table;
    }

    public TableOfContents getTableOfContents() {
        return tableOfContents;
    }

    public void setTableOfContents(TableOfContents tableOfContents) {
        this.tableOfContents = tableOfContents;
    }

    public ToDo getToDo() {
        return toDo;
    }

    public void setToDo(ToDo toDo) {
        this.toDo = toDo;
    }

    public ColoredRichTextBlock getToggle() {
        return toggle;
    }

    public void setToggle(ColoredRichTextBlock toggle) {
        this.toggle = toggle;
    }

    public FileUnion getVideo() {
        return video;
    }

    public void setVideo(FileUnion video) {
        this.video = video;
    }

    public enum BlockType {
        BOOKMARK,
        BREADCRUMB,
        BULLETED_LIST_ITEM,
        CALLOUT,
        CHILD_DATABASE,
        CHILD_PAGE,
        COLUMN,
        COLUMN_LIST,
        DIVIDER,
        EMBED,
        EQUATION,
        FILE,
        HEADING_1,
        HEADING_2,
        HEADING_3,
        IMAGE,
        LINK_PREVIEW,
        LINK_TO_PAGE,
        NUMBERED_LIST_ITEM,
        PARAGRAPH,
        PDF,
        QUOTE,
        SYNCED_BLOCK,
        TABLE,
        TABLE_OF_CONTENTS,
        TABLE_ROW,
        TEMPLATE,
        TO_DO,
        TOGGLE,
        UNSUPPORTED,
        VIDEO
    }
}

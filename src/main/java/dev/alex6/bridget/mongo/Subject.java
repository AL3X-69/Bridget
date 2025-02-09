package dev.alex6.bridget.mongo;

import dev.alex6.bridget.notion.entities.Color;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "Subjects")
public class Subject {
    @Id
    private String id;
    private String name;
    private Color color;
    private String emoji;
    private String page;
    private List<String> keywords;

    public Subject() {}

    public Subject(String id, String name, Color color, String emoji, String page, List<String> keywords) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.emoji = emoji;
        this.page = page;
        this.keywords = keywords;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public String getPage() {
        return page;
    }

    public void setPage(String page) {
        this.page = page;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    @Transient
    public boolean isMatchingWithTitle(String title) {
        for (String keyword : keywords) {
            if (StringUtils.containsIgnoreCase(title, keyword)) return true;
        }
        return false;
    }
}

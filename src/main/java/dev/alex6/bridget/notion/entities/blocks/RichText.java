package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.ExtendedColor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collections;
import java.util.List;

public class RichText {
    private Type type;
    private Text text;
    private Mention mention;
    private Equation equation;
    private Annotations annotations;
    private String plainText;
    private String href;

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Text getText() {
        return text;
    }

    public void setText(Text text) {
        this.text = text;
    }

    public Mention getMention() {
        return mention;
    }

    public void setMention(Mention mention) {
        this.mention = mention;
    }

    public Equation getEquation() {
        return equation;
    }

    public void setEquation(Equation equation) {
        this.equation = equation;
    }

    public Annotations getAnnotations() {
        return annotations;
    }

    public void setAnnotations(Annotations annotations) {
        this.annotations = annotations;
    }

    public String getPlainText() {
        return plainText;
    }

    public void setPlainText(String plainText) {
        this.plainText = plainText;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public enum Type {
        TEXT,
        MENTION,
        EQUATION
    }

    public static @NotNull RichText create(String s) {
        RichText richText = new RichText();
        richText.text = Text.create(s);
        return richText;
    }

    @Contract("_ -> new")
    public static @NotNull @Unmodifiable List<RichText> createSimple(String s) {
        return Collections.singletonList(create(s));
    }

    public static class Annotations {
        private Boolean bold;
        private Boolean italic;
        private Boolean strikethrough;
        private Boolean underline;
        private Boolean code;
        private ExtendedColor color;

        public Boolean isBold() {
            return bold;
        }

        public void setBold(Boolean bold) {
            this.bold = bold;
        }

        public Boolean isItalic() {
            return italic;
        }

        public void setItalic(Boolean italic) {
            this.italic = italic;
        }

        public Boolean isStrikethrough() {
            return strikethrough;
        }

        public void setStrikethrough(Boolean strikethrough) {
            this.strikethrough = strikethrough;
        }

        public Boolean isUnderline() {
            return underline;
        }

        public void setUnderline(Boolean underline) {
            this.underline = underline;
        }

        public Boolean isCode() {
            return code;
        }

        public void setCode(Boolean code) {
            this.code = code;
        }

        public ExtendedColor getColor() {
            return color;
        }

        public void setColor(ExtendedColor color) {
            this.color = color;
        }
    }

    public static class Text {
        private String content;
        private String link;

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }

        public static @NotNull Text create(String s) {
            Text t = new Text();
            t.content = s;
            return t;
        }
    }
}

package dev.alex6.bridget.mongo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.alex6.bridget.util.JacksonUtils;
import dev.alex6.bridget.util.NotionJsonUtils;
import net.fortuna.ical4j.model.ConstraintViolationException;
import net.fortuna.ical4j.model.component.VEvent;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;

public class CourseImpl {
    private String id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Subject subject;
    private String name;
    private String page;
    private boolean written;
    private LocalDateTime writtenOn;

    public CourseImpl(String id, LocalDateTime startTime, LocalDateTime endTime, String location, Subject subject, String name, String page, boolean written, LocalDateTime writtenOn) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.subject = subject;
        this.name = name;
        this.page = page;
        this.written = written;
        this.writtenOn = writtenOn;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPage() {
        return page;
    }

    public void setPage(String page) {
        this.page = page;
    }

    public boolean isWritten() {
        return written;
    }

    public void setWritten(boolean written) {
        this.written = written;
    }

    public LocalDateTime getWrittenOn() {
        return writtenOn;
    }

    public void setWrittenOn(LocalDateTime writtenOn) {
        this.writtenOn = writtenOn;
    }

    public ObjectMapper getMapper() {
        return mapper;
    }

    @JsonIgnore
    private final ObjectMapper mapper = JacksonUtils.createMapper();

    public static @NotNull CourseImpl fromCourse(@NotNull Course course, @Nullable Subject subject) {
        return new CourseImpl(
                course.getId(),
                course.getStartTime(),
                course.getEndTime(),
                course.getLocation(),
                subject,
                course.getName(),
                course.getPage(),
                course.isWritten(),
                course.getWrittenOn()
        );
    }

    public static @NotNull CourseImpl fromVEvent(@NotNull VEvent vEvent, @Nullable Subject subject) {
        String name = vEvent.getSummary().getValue();

        String location;
        try {
            location = vEvent.getLocation().getValue();
        } catch (NullPointerException | ConstraintViolationException e) {
            location = "";
        }

        return new CourseImpl(
                DigestUtils.sha1Hex(vEvent.getUid().orElseThrow().getValue()).substring(0, 10),
                LocalDateTime.from(vEvent.getDateTimeStart().getDate()),
                LocalDateTime.from(vEvent.getDateTimeEnd().getDate()),
                location,
                subject,
                name,
                null,
                false,
                null
        );
    }

    public ObjectNode toPropertiesJson() {
        ObjectNode node = mapper.createObjectNode();
        ObjectNode dateNode = mapper.createObjectNode();
        dateNode.put("start", startTime.toString());
        dateNode.put("end", endTime.toString());
        node.set("Date", mapper.createObjectNode().set("date", dateNode));
        node.set("Lieu", NotionJsonUtils.buildRichText(location));
        node.set("Id", NotionJsonUtils.buildRichText(id));
        node.set("Cours", mapper.createObjectNode().set("select",
                mapper.createObjectNode().put("name", subject.getName())));
        node.set("Nom", NotionJsonUtils.buildTextBlock(name, "title"));
        return node;
    }
}

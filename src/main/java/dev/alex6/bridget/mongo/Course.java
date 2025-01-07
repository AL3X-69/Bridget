package dev.alex6.bridget.mongo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.alex6.bridget.util.JacksonUtils;
import dev.alex6.bridget.util.NotionJsonUtils;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.Location;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Document(collection = "Courses")
public class Course {
    @Id
    private String id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String course;
    private String name;
    private String page;
    private boolean written;
    private LocalDateTime writtenOn;
    private List<Review> reviews;

    @Transient
    public static final String[] VALID_COURSE_NAMES = {"AFGSU", "BMCP", "Cardiologie", "HGE", "SHS", "Pneumologie",
            "Sémiologie Générale", "LCA", "Imagerie", "Urologie-Néphrologie", "Gynéco BDR", "Rhumatologie - Orthopédie",
            "MNE", "Immunologie", "Autre"};
    @Transient
    private final ObjectMapper mapper = JacksonUtils.createMapper();

    public Course() {}

    public Course(LocalDateTime startTime, LocalDateTime endTime, String location, String id, String course, String name) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.id = id;
        this.course = course;
        this.name = name;
        this.written = false;
        this.reviews = new LinkedList<>();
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private static String validateCourseName(@NotNull String s) {
        Optional<String> valid = Arrays.stream(VALID_COURSE_NAMES)
                .filter(c -> s.toUpperCase().startsWith(c.toUpperCase()))
                .findFirst();
        return valid.orElse("Autre");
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

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    public static class Review {
        private LocalDate date;
        private int number;
        private boolean qcm;
        private boolean rereading;
        private int qcmEfficacity;
        private boolean done;

        public Review() {}

        public Review(LocalDate date, int number, boolean qcm, boolean rereading, int qcmEfficacity, boolean done) {
            this.date = date;
            this.number = number;
            this.qcm = qcm;
            this.rereading = rereading;
            this.qcmEfficacity = qcmEfficacity;
            this.done = done;
        }

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public boolean isQcm() {
            return qcm;
        }

        public void setQcm(boolean qcm) {
            this.qcm = qcm;
        }

        public boolean isRereading() {
            return rereading;
        }

        public void setRereading(boolean rereading) {
            this.rereading = rereading;
        }

        public int getQcmEfficacity() {
            return qcmEfficacity;
        }

        public void setQcmEfficacity(int qcmEfficacity) {
            this.qcmEfficacity = qcmEfficacity;
        }

        public Review getNextReview() {
            if (number >= 5) return null;
            return new Review(
                    date.plusDays((int) (Math.pow(2, number + 1) - Math.pow(2, number))),
                    number + 1,
                    number % 2 == 1,
                    true,
                    -1,
                    false
            );
        }
    }

    @Contract("_ -> new")
    public static @NotNull Course fromVEvent(@NotNull VEvent vEvent) {
        String name = vEvent.getSummary().orElseThrow().getValue();
        return new Course(
                LocalDateTime.from(vEvent.getDateTimeStart().orElseThrow().getDate()),
                LocalDateTime.from(vEvent.getDateTimeEnd().orElseThrow().getDate()),
                vEvent.getLocation().map(Location::getValue).orElse(""),
                DigestUtils.sha1Hex(vEvent.getUid().orElseThrow().getValue()).substring(0, 10),
                validateCourseName(name),
                name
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
        node.set("Cours", mapper.createObjectNode().set("select", mapper.createObjectNode().put("name", course)));
        node.set("Nom", NotionJsonUtils.buildTextBlock(name, "title"));
        return node;
    }
}

package dev.alex6.bridget.mongo;

import net.fortuna.ical4j.model.ConstraintViolationException;
import net.fortuna.ical4j.model.component.VEvent;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Document(collection = "Courses")
public class Course {
    @Id
    private String id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String subjectId;
    private String name;
    private String page;
    private boolean written;
    private LocalDateTime writtenOn;
    private List<Review> reviews;

    public Course() {}

    public Course(LocalDateTime startTime, LocalDateTime endTime, String location, String id, String subjectId,
                  String name) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.id = id;
        this.subjectId = subjectId;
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

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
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
        private int qcmEfficiency;
        private boolean done;

        public Review() {}

        public Review(LocalDate date, int number, boolean qcm, boolean rereading, int qcmEfficiency, boolean done) {
            this.date = date;
            this.number = number;
            this.qcm = qcm;
            this.rereading = rereading;
            this.qcmEfficiency = qcmEfficiency;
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

        public int getQcmEfficiency() {
            return qcmEfficiency;
        }

        public void setQcmEfficiency(int qcmEfficiency) {
            this.qcmEfficiency = qcmEfficiency;
        }

        public boolean isDone() {
            return done;
        }

        public void setDone(boolean done) {
            this.done = done;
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

    public static @NotNull Course fromVEvent(@NotNull VEvent vEvent) {
        String name = vEvent.getSummary().getValue();

        String location;
        try {
            location = vEvent.getLocation().getValue();
        } catch (NullPointerException | ConstraintViolationException e) {
            location = "";
        }

        return new Course(
                LocalDateTime.from(vEvent.getDateTimeStart().getDate()),
                LocalDateTime.from(vEvent.getDateTimeEnd().getDate()),
                location,
                DigestUtils.sha1Hex(vEvent.getUid().orElseThrow().getValue()).substring(0, 10),
                null,
                name
        );
    }
}

package dev.alex6.bridget.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "Items")
public class Item {
    @Id
    private String id;
    private int number;
    private String title;
    private List<String> linkedCourses;
    private String mainCollege;
    private List<String> linkedColleges;
    private LocalDate seen;
    private LocalDate scheduledDate;
    private LocalDate nextReview;
    private Difficulty difficulty;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getLinkedCourses() {
        return linkedCourses;
    }

    public void setLinkedCourses(List<String> linkedCourses) {
        this.linkedCourses = linkedCourses;
    }

    public String getMainCollege() {
        return mainCollege;
    }

    public void setMainCollege(String mainCollege) {
        this.mainCollege = mainCollege;
    }

    public List<String> getLinkedColleges() {
        return linkedColleges;
    }

    public void setLinkedColleges(List<String> linkedColleges) {
        this.linkedColleges = linkedColleges;
    }

    public LocalDate getSeen() {
        return seen;
    }

    public void setSeen(LocalDate seen) {
        this.seen = seen;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDate getNextReview() {
        return nextReview;
    }

    public void setNextReview(LocalDate nextReview) {
        this.nextReview = nextReview;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public enum Difficulty {
        EASY(7),
        NORMAL(3),
        HARD(1);
        private final int initialInterval;

        Difficulty(int initialInterval) {
            this.initialInterval = initialInterval;
        }

        public int getInitialInterval() {
            return initialInterval;
        }
    }
}

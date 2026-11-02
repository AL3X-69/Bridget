package dev.alex6.bridget.mongo;

import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "ItemReviews")
public class ItemReview {
    @Id
    private String id;
    private String itemId;
    private LocalDate initialDate;
    private LocalDateTime completedAt;
    private int interval;
    private ReviewRating rating;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public LocalDate getInitialDate() {
        return initialDate;
    }

    public void setInitialDate(LocalDate initialDate) {
        this.initialDate = initialDate;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public ReviewRating getRating() {
        return rating;
    }

    public void setRating(ReviewRating rating) {
        this.rating = rating;
    }

    // TODO: impl use of item difficulty
    @BsonIgnore
    public int getNewInterval() {
        int newInterval = interval;

        switch (rating) {
            case EASY -> newInterval *= 3;
            case GOOD -> newInterval *= 2;
            case HARD -> newInterval = (int) Math.floor(newInterval * 1.5);
            case FAIL -> newInterval = 1;
        }

        return Math.min(newInterval, 180);
    }

    public enum ReviewRating {
        EASY, GOOD, HARD, FAIL
    }
}

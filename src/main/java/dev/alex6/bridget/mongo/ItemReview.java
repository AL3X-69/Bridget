package dev.alex6.bridget.mongo;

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
    private int rating; // 0 = bad keep stage, 1 = ok next stage, 2 = good skip stage

}

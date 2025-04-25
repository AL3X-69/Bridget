package dev.alex6.bridget.notion.entities.properties;

import dev.alex6.bridget.notion.entities.NotionDate;
import dev.alex6.bridget.notion.entities.User;

public class Verification {
    private String state;
    private User verifiedBy;
    private NotionDate date;

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public User getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(User verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public NotionDate getDate() {
        return date;
    }

    public void setDate(NotionDate date) {
        this.date = date;
    }
}

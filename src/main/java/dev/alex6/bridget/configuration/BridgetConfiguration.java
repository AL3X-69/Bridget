package dev.alex6.bridget.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.Map;

@ConfigurationProperties("bridget")
@Configuration
public class BridgetConfiguration {
    private String adeUrl;
    private Map<String, String> emotes;
    private LocalDate sessionStart;
    private LocalDate examDate;
    @NestedConfigurationProperty
    private DiscordConfiguration discord;
    @NestedConfigurationProperty
    private NotionConfiguration notion;

    public String getAdeUrl() {
        return adeUrl;
    }

    public void setAdeUrl(String adeUrl) {
        this.adeUrl = adeUrl;
    }

    public LocalDate getSessionStart() {
        return sessionStart;
    }

    public void setSessionStart(LocalDate sessionStart) {
        this.sessionStart = sessionStart;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public DiscordConfiguration getDiscord() {
        return discord;
    }

    public void setDiscord(DiscordConfiguration discord) {
        this.discord = discord;
    }

    public NotionConfiguration getNotion() {
        return notion;
    }

    public void setNotion(NotionConfiguration notion) {
        this.notion = notion;
    }

    public Map<String, String> getEmotes() {
        return emotes;
    }

    public void setEmotes(Map<String, String> emotes) {
        this.emotes = emotes;
    }
}

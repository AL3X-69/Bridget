package dev.alex6.bridget.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;

@ConfigurationProperties("bridget")
@Configuration
public class BridgetConfiguration {
    private boolean adeEnabled = true;
    private String adeUrl;
    private String username;
    private String password;
    private String secretKey;
    private Map<String, String> emotes;
    private LocalDate sessionStart;
    private LocalDate examDate;
    private Duration tokenDuration;
    @NestedConfigurationProperty
    private DiscordConfiguration discord;
    @NestedConfigurationProperty
    private NotionConfiguration notion;

    public boolean isAdeEnabled() {
        return adeEnabled;
    }

    public void setAdeEnabled(boolean adeEnabled) {
        this.adeEnabled = adeEnabled;
    }

    public String getAdeUrl() {
        return adeUrl;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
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

    public Duration getTokenDuration() {
        return tokenDuration;
    }

    public void setTokenDuration(Duration tokenDuration) {
        this.tokenDuration = tokenDuration;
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

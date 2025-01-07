package dev.alex6.bridget.notion.entities;

import java.time.LocalDateTime;

public class FileUnion extends TypedObject {
    private File file;
    private ExternalFile external;

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public ExternalFile getExternal() {
        return external;
    }

    public void setExternal(ExternalFile external) {
        this.external = external;
    }

    public static class ExternalFile {
        private String url;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class File {
        private String url;
        private LocalDateTime expiryTime;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }

        public void setExpiryTime(LocalDateTime expiryTime) {
            this.expiryTime = expiryTime;
        }
    }
}

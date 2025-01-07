package dev.alex6.bridget.search;

import java.util.List;

public interface SearchProvider {
    List<SearchResult> search(String q);
    String getProviderName();
    String getProviderId();

    class SearchResult {
        private String title;
        private String content;
        private String id;

        public SearchResult(String title, String content, String id) {
            this.title = title;
            this.content = content;
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }
}

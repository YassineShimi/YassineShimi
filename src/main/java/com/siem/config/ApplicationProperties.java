package com.siem.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siem")
public class ApplicationProperties {

    private final Elasticsearch elasticsearch = new Elasticsearch();
    private final Ai ai = new Ai();

    public Elasticsearch getElasticsearch() {
        return elasticsearch;
    }

    public Ai getAi() {
        return ai;
    }

    public static class Elasticsearch {
        private String baseUrl;
        private String searchPath;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getSearchPath() {
            return searchPath;
        }

        public void setSearchPath(String searchPath) {
            this.searchPath = searchPath;
        }
    }

    public static class Ai {
        private String baseUrl;
        private String scoringPath;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getScoringPath() {
            return scoringPath;
        }

        public void setScoringPath(String scoringPath) {
            this.scoringPath = scoringPath;
        }
    }
}

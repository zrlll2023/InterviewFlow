package com.interviewflow.config;

public class AiConfigHolder {
    private static final ThreadLocal<AiConfig> HOLDER = new ThreadLocal<>();

    public static void set(String apiKey, String baseUrl, String model) {
        AiConfig config = new AiConfig();
        config.setApiKey(apiKey);
        config.setBaseUrl(baseUrl);
        config.setModel(model);
        HOLDER.set(config);
    }

    public static AiConfig get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static String getApiKey() {
        AiConfig config = get();
        return config != null ? config.getApiKey() : null;
    }

    public static String getBaseUrl() {
        AiConfig config = get();
        return config != null ? config.getBaseUrl() : null;
    }

    public static String getModel() {
        AiConfig config = get();
        return config != null ? config.getModel() : null;
    }

    @lombok.Data
    public static class AiConfig {
        private String apiKey;
        private String baseUrl;
        private String model;
    }
}

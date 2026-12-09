package com.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Locale;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties properties = new Properties();
    private static final String environment;

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found in resources");
            }
            properties.load(input);

            environment = System.getProperty("test.environment",
                    System.getenv().getOrDefault("TEST_ENV", "local")).trim().toLowerCase(Locale.ROOT);
            if (!environment.matches("local|dev|qa|uat|prod")) {
                throw new IllegalArgumentException("Unsupported test.environment '" + environment
                        + "'. Choose local, dev, qa, uat, or prod.");
            }

            if (!"local".equals(environment)) {
                String profilePath = "environments/" + environment + ".properties";
                try (InputStream profile = ConfigReader.class.getClassLoader().getResourceAsStream(profilePath)) {
                    if (profile == null) {
                        throw new IllegalStateException("Environment profile was not found: " + profilePath);
                    }
                    properties.load(profile);
                }
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        if (trimmed.matches("\\$\\{[A-Za-z_][A-Za-z0-9_]*}")) {
            String variable = trimmed.substring(2, trimmed.length() - 1);
            String resolved = System.getProperty(variable, System.getenv(variable));
            return resolved == null ? "" : resolved.trim();
        }
        return trimmed;
    }

    public static String getEnvironment() { return environment; }
    public static String getBaseUrl() {
        String baseUrl = get("base.url");
        if (baseUrl == null || baseUrl.isBlank()) {
            String variable = environment.toUpperCase(Locale.ROOT) + "_BASE_URL";
            throw new IllegalStateException("No base URL configured for environment '" + environment
                    + "'. Set " + variable + " or pass -Dbase.url=https://...");
        }
        URI uri = URI.create(baseUrl);
        if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalStateException("base.url must use http or https for environment '" + environment + "'");
        }
        return baseUrl;
    }
    public static String getBrowser() { return get("browser"); }
    public static boolean isHeadless() { return Boolean.parseBoolean(get("headless")); }
    public static int getImplicitWaitSeconds() { return Integer.parseInt(get("implicit.wait.seconds")); }
    public static int getExplicitWaitSeconds() { return Integer.parseInt(get("explicit.wait.seconds")); }
    public static String getUsername() { return get("username"); }
    public static String getPassword() { return get("password"); }
}

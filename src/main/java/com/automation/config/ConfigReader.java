package com.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found in resources");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public static String getBaseUrl() { return get("base.url"); }
    public static String getBrowser() { return get("browser"); }
    public static boolean isHeadless() { return Boolean.parseBoolean(get("headless")); }
    public static int getImplicitWaitSeconds() { return Integer.parseInt(get("implicit.wait.seconds")); }
    public static int getExplicitWaitSeconds() { return Integer.parseInt(get("explicit.wait.seconds")); }
    public static String getUsername() { return get("username"); }
    public static String getPassword() { return get("password"); }
}

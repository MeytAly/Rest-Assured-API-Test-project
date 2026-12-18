package com.project.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final Properties PROPERTIES = loadProperties();

    private TestConfig() {
    }

    public static String baseUri() {
        return value("api.baseUri", "https://jsonplaceholder.typicode.com");
    }

    public static long maxResponseTimeMs() {
        return longValue("max.response.time.ms", 2000L);
    }

    public static int connectionTimeoutMs() {
        return intValue("timeout.connection.ms", 5000);
    }

    public static int socketTimeoutMs() {
        return intValue("timeout.socket.ms", 5000);
    }

    private static String value(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String propertyValue = PROPERTIES.getProperty(key);
        return propertyValue == null || propertyValue.isBlank() ? defaultValue : propertyValue.trim();
    }

    private static long longValue(String key, long defaultValue) {
        try {
            return Long.parseLong(value(key, Long.toString(defaultValue)));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Geçersiz sayısal yapılandırma değeri: " + key, exception);
        }
    }

    private static int intValue(String key, int defaultValue) {
        try {
            return Integer.parseInt(value(key, Integer.toString(defaultValue)));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Geçersiz sayısal yapılandırma değeri: " + key, exception);
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = TestConfig.class.getClassLoader()
                .getResourceAsStream("test-config.properties")) {
            if (input == null) {
                throw new IllegalStateException("test-config.properties kaynakları altında bulunamadı");
            }
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("test-config.properties okunamadı", exception);
        }
    }
}

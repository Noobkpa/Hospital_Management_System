package com.hospital.config;

public class MailConfig {
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String from;
    private final boolean sslEnabled;

    private MailConfig(String host, int port, String username, String password, String from, boolean sslEnabled) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;
        this.sslEnabled = sslEnabled;
    }

    public static MailConfig fromEnv() {
        String username = env("MAIL_USERNAME");
        return new MailConfig(
                env("MAIL_SMTP_HOST"),
                parsePort(env("MAIL_SMTP_PORT")),
                username,
                env("MAIL_PASSWORD"),
                defaultIfBlank(env("MAIL_FROM"), username),
                parseBoolean(env("MAIL_SMTP_SSL"), parsePort(env("MAIL_SMTP_PORT")) == 465)
        );
    }

    public boolean isReady() {
        return !isBlank(host) && !isBlank(username) && !isBlank(password) && !isBlank(from);
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFrom() {
        return from;
    }

    public boolean isSslEnabled() {
        return sslEnabled;
    }

    private static String env(String key) {
        String value = System.getenv(key);
        return value == null ? "" : value.trim();
    }

    private static int parsePort(String value) {
        if (isBlank(value)) {
            return 587;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 587;
        }
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    private static boolean parseBoolean(String value, boolean defaultValue) {
        if (isBlank(value)) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(value.trim()) || "1".equals(value.trim()) || "yes".equalsIgnoreCase(value.trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

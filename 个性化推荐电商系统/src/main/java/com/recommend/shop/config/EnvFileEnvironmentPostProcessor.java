package com.recommend.shop.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class EnvFileEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "envFile";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        File envFile = new File(System.getProperty("user.dir"), ".env");
        if (!envFile.exists() || !envFile.isFile()) {
            return;
        }
        Map<String, Object> values = readEnvFile(envFile);
        if (values.isEmpty()) {
            return;
        }
        normalizeDatasourceUrl(values);
        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, values));
    }

    private static Map<String, Object> readEnvFile(File envFile) {
        Map<String, Object> values = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(envFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring(7).trim();
                }
                int idx = trimmed.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, idx).trim();
                String value = trimmed.substring(idx + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\""))
                    || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException ignored) {
            return new LinkedHashMap<>();
        }
        return values;
    }

    private static void normalizeDatasourceUrl(Map<String, Object> values) {
        Object raw = values.get("DATABASE_URL");
        if (raw == null) {
            return;
        }
        String url = String.valueOf(raw).trim();
        if (url.isEmpty() || url.startsWith("jdbc:")) {
            return;
        }
        if (!url.startsWith("mysql+pymysql://")) {
            return;
        }
        try {
            String normalized = "mysql://" + url.substring("mysql+pymysql://".length());
            URI uri = URI.create(normalized);
            String userInfo = uri.getUserInfo();
            String username = null;
            String password = null;
            if (userInfo != null && !userInfo.isEmpty()) {
                String[] split = userInfo.split(":", 2);
                username = URLDecoder.decode(split[0], StandardCharsets.UTF_8);
                if (split.length > 1) {
                    password = URLDecoder.decode(split[1], StandardCharsets.UTF_8);
                }
            }
            String dbPath = uri.getPath() == null ? "" : uri.getPath();
            if (dbPath.startsWith("/")) {
                dbPath = dbPath.substring(1);
            }
            String query = uri.getQuery();
            String jdbcUrl = "jdbc:mysql://" + uri.getHost() + ":" + uri.getPort() + "/" + dbPath;
            if (query != null && !query.isEmpty()) {
                jdbcUrl += "?" + query;
            }
            values.put("SPRING_DATASOURCE_URL", jdbcUrl);
            if (username != null) {
                values.put("SPRING_DATASOURCE_USERNAME", username);
            }
            if (password != null) {
                values.put("SPRING_DATASOURCE_PASSWORD", password);
            }
        } catch (Exception ignored) {
            // keep original value when URL parsing fails
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

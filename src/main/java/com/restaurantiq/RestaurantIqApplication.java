package com.restaurantiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
public class RestaurantIqApplication {
    public static void main(String[] args) {
        configureHostedDatabase();
        SpringApplication.run(RestaurantIqApplication.class, args);
    }

    private static void configureHostedDatabase() {
        String url = System.getenv("DATABASE_URL");
        if (url == null || url.isBlank()) return;
        URI uri = URI.create(url);
        String[] credentials = uri.getRawUserInfo().split(":", 2);
        if (credentials.length != 2 || uri.getHost() == null) throw new IllegalArgumentException("Invalid DATABASE_URL");
        String host = uri.getHost().contains(":") ? "[" + uri.getHost() + "]" : uri.getHost();
        String port = uri.getPort() < 0 ? "" : ":" + uri.getPort();
        System.setProperty("spring.datasource.url", "jdbc:postgresql://" + host + port + uri.getRawPath()
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()));
        System.setProperty("spring.datasource.username", decode(credentials[0]));
        System.setProperty("spring.datasource.password", decode(credentials[1]));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}

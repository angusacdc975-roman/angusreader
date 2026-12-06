package com.angusreader.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cloudinary cloudinary, Pagination pagination) {

    public record Jwt(String secret, int expirationDays) {}

    public record Cloudinary(String cloudName, String apiKey, String apiSecret, String folder) {}

    public record Pagination(int defaultLimit, int maxLimit) {}
}

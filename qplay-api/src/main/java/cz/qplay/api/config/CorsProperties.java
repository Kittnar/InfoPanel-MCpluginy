package cz.qplay.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "qplay.cors")
public record CorsProperties(String allowedOrigins) {
}

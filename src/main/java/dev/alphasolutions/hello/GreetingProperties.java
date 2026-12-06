package dev.alphasolutions.hello;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record GreetingProperties(String greeting) {
}

package dev.alphasolutions.hello;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Validated
@EnableConfigurationProperties(GreetingProperties.class)
public class GreetingController {

    private final GreetingProperties properties;

    public GreetingController(GreetingProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/greetings/{name}")
    public Greeting greet(@PathVariable
                          @NotBlank
                          @Size(max = 40)
                          @Pattern(regexp = "[\\p{L} '-]+", message = "name contains invalid characters")
                          String name) {
        return new Greeting(properties.greeting() + ", " + name.trim() + "!");
    }

    public record Greeting(String message) {
    }
}

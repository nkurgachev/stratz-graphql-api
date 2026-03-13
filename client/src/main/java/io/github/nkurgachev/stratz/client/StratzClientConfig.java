package io.github.nkurgachev.stratz.client;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "stratz.api")
public class StratzClientConfig {
    @NotBlank
    private String baseUrl;
    @NotBlank
    private String token;
}

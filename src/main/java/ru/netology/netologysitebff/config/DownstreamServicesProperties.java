package ru.netology.netologysitebff.config;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@NoArgsConstructor
@Validated
@ConfigurationProperties(prefix = "services")
public class DownstreamServicesProperties {
    @NotBlank
    private String userServiceUrl;

    @NotBlank
    private String orderServiceUrl;
}

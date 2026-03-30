package ru.netology.netologysitebff.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient userServiceRestClient(DownstreamServicesProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getUserServiceUrl())
                .build();
    }

    @Bean
    RestClient orderServiceRestClient(DownstreamServicesProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getOrderServiceUrl())
                .build();
    }
}

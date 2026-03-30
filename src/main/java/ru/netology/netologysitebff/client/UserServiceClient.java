package ru.netology.netologysitebff.client;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import ru.netology.netologysitebff.dto.UserDto;

@Component
public class UserServiceClient {
    private final RestClient restClient;

    public UserServiceClient(@Qualifier("userServiceRestClient") RestClient userServiceRestClient) {
        this.restClient = userServiceRestClient;
    }

    public Optional<UserDto> getUser(long userId) {
        try {
            UserDto user = restClient.get()
                    .uri("/api/users/{userId}", userId)
                    .retrieve()
                    .body(UserDto.class);
            return Optional.ofNullable(user);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                return Optional.empty();
            }
            throw exception;
        }
    }
}

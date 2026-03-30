package ru.netology.netologysitebff.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import ru.netology.netologysitebff.dto.OrderDto;

import java.util.List;

@Component
public class OrderServiceClient {
    private static final ParameterizedTypeReference<List<OrderDto>> ORDER_LIST_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public OrderServiceClient(@Qualifier("orderServiceRestClient") RestClient orderServiceRestClient) {
        this.restClient = orderServiceRestClient;
    }

    public List<OrderDto> getOrdersByUser(long userId) {
        try {
            List<OrderDto> orders = restClient.get()
                    .uri("/api/orders/by-user/{userId}", userId)
                    .retrieve()
                    .body(ORDER_LIST_TYPE);
            return orders == null ? List.of() : orders;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                return List.of();
            }
            throw exception;
        }
    }
}

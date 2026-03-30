package ru.netology.netologysitebff.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.netology.netologysitebff.client.OrderServiceClient;
import ru.netology.netologysitebff.client.UserServiceClient;
import ru.netology.netologysitebff.dto.OrderDto;
import ru.netology.netologysitebff.dto.UserDto;
import ru.netology.netologysitebff.dto.UserProfileResponse;
import ru.netology.netologysitebff.exception.UserNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserProfileService {
    private final UserServiceClient userServiceClient;
    private final OrderServiceClient orderServiceClient;

    public UserProfileResponse getUserProfile(long userId) {
        UserDto user = userServiceClient.getUser(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        List<OrderDto> orders = orderServiceClient.getOrdersByUser(userId);

        return new UserProfileResponse(user, orders);
    }
}

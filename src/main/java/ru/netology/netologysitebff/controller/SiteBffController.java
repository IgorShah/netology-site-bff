package ru.netology.netologysitebff.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import ru.netology.netologysitebff.dto.UserProfileResponse;
import ru.netology.netologysitebff.service.UserProfileService;

@RestController
@RequiredArgsConstructor
public class SiteBffController {
    private final UserProfileService userProfileService;

    @GetMapping("/api/site-bff/user/{userId}")
    public UserProfileResponse getUserProfile(@PathVariable long userId) {
        return userProfileService.getUserProfile(userId);
    }
}

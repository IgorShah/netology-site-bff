package ru.netology.netologysitebff.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(long userId) {
        super("User with id=%s was not found".formatted(userId));
    }
}

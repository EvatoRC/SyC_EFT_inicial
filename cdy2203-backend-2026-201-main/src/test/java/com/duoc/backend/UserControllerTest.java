package com.duoc.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void registerUserShouldReturnCreatedWithUserResponseWhenRequestIsValid() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("carlos");
        request.setEmail("carlos@mail.com");
        request.setPassword("secret123");

        User user = new User();
        user.setId(1);
        user.setUsername("carlos");
        user.setEmail("carlos@mail.com");

        when(userService.registerUser(request)).thenReturn(user);

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertInstanceOf(UserResponse.class, response.getBody());
        UserResponse body = (UserResponse) response.getBody();
        assertEquals(1, body.getId());
        assertEquals("carlos", body.getUsername());
        assertEquals("carlos@mail.com", body.getEmail());
    }

    @Test
    void registerUserShouldReturnBadRequestWhenUsernameAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("carlos");
        request.setEmail("carlos@mail.com");
        request.setPassword("secret123");

        when(userService.registerUser(request)).thenThrow(new IllegalArgumentException("Username already exists"));

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertInstanceOf(Map.class, response.getBody());
        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals("Username already exists", error.get("message"));
    }

    @Test
    void registerUserShouldReturnBadRequestWhenRequestIsNull() {
        when(userService.registerUser(null)).thenThrow(new IllegalArgumentException("Request body is required"));

        ResponseEntity<?> response = userController.registerUser(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void registerUserShouldReturnBadRequestWhenEmailAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("carlos");
        request.setEmail("dup@mail.com");
        request.setPassword("secret123");

        when(userService.registerUser(request)).thenThrow(new IllegalArgumentException("Email already exists"));

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals("Email already exists", error.get("message"));
    }
}

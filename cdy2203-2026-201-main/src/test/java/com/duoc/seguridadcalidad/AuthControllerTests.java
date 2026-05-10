package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @InjectMocks
    private AuthController authController;

    // ── POST /api/auth/login ──────────────────────────────────────────────────

    @Test
    void loginShouldReturnNoContentAndSetCookieWhenCredentialsValid() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("carlos");
        authRequest.setPassword("secret");

        AuthResponse authResponse = new AuthResponse("valid-jwt");

        ResponseCookie cookie = ResponseCookie.from("AUTH_TOKEN", "valid-jwt")
                .httpOnly(true).path("/").build();

        when(backendService.login(authRequest)).thenReturn(authResponse);
        when(jwtCookieService.createAuthCookie("valid-jwt")).thenReturn(cookie);

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNotNull(response.getHeaders().get("Set-Cookie"));
    }

    @Test
    void loginShouldReturnStatusFromBackendWhenHttpStatusCodeExceptionThrown() {
        AuthRequest authRequest = new AuthRequest();
        when(backendService.login(authRequest))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void loginShouldReturnServiceUnavailableWhenBackendIsDown() {
        AuthRequest authRequest = new AuthRequest();
        when(backendService.login(authRequest))
                .thenThrow(new ResourceAccessException("Connection refused"));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    }

    @Test
    void loginShouldReturnInternalServerErrorOnUnexpectedException() {
        AuthRequest authRequest = new AuthRequest();
        when(backendService.login(authRequest)).thenThrow(new RuntimeException("Unexpected"));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ── POST /api/auth/logout ─────────────────────────────────────────────────

    @Test
    void logoutShouldReturnNoContentAndClearCookie() {
        ResponseCookie clearCookie = ResponseCookie.from("AUTH_TOKEN", "")
                .maxAge(0).httpOnly(true).path("/").build();
        when(jwtCookieService.clearAuthCookie()).thenReturn(clearCookie);

        ResponseEntity<Void> response = authController.logout();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNotNull(response.getHeaders().get("Set-Cookie"));
    }

    // ── GET /api/auth/session ─────────────────────────────────────────────────

    @Test
    void sessionShouldReturnNoContentWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");

        ResponseEntity<Void> response = authController.session(request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void sessionShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Void> response = authController.session(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}

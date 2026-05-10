package com.duoc.seguridadcalidad;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class JwtCookieServiceTests {

    private JwtCookieService jwtCookieService;

    @BeforeEach
    void setUp() {
        // secure=false, maxAge=3600, sameSite=Strict
        jwtCookieService = new JwtCookieService(false, 3600L, "Strict");
    }

    // ── createAuthCookie ──────────────────────────────────────────────────────

    @Test
    void createAuthCookieShouldReturnCookieWithCorrectName() {
        ResponseCookie cookie = jwtCookieService.createAuthCookie("my-token");
        assertEquals(JwtCookieService.COOKIE_NAME, cookie.getName());
    }

    @Test
    void createAuthCookieShouldReturnCookieWithCorrectValue() {
        ResponseCookie cookie = jwtCookieService.createAuthCookie("my-token");
        assertEquals("my-token", cookie.getValue());
    }

    @Test
    void createAuthCookieShouldBeHttpOnly() {
        ResponseCookie cookie = jwtCookieService.createAuthCookie("my-token");
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    void createAuthCookieShouldHaveCorrectMaxAge() {
        ResponseCookie cookie = jwtCookieService.createAuthCookie("my-token");
        assertEquals(3600L, cookie.getMaxAge().getSeconds());
    }

    // ── clearAuthCookie ───────────────────────────────────────────────────────

    @Test
    void clearAuthCookieShouldReturnCookieWithEmptyValue() {
        ResponseCookie cookie = jwtCookieService.clearAuthCookie();
        assertEquals("", cookie.getValue());
    }

    @Test
    void clearAuthCookieShouldHaveMaxAgeZero() {
        ResponseCookie cookie = jwtCookieService.clearAuthCookie();
        assertEquals(0L, cookie.getMaxAge().getSeconds());
    }

    @Test
    void clearAuthCookieShouldReturnCookieWithCorrectName() {
        ResponseCookie cookie = jwtCookieService.clearAuthCookie();
        assertEquals(JwtCookieService.COOKIE_NAME, cookie.getName());
    }

    // ── extractToken ──────────────────────────────────────────────────────────

    @Test
    void extractTokenShouldReturnTokenFromAuthorizationHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer my-bearer-token");

        String token = jwtCookieService.extractToken(request);

        assertEquals("my-bearer-token", token);
    }

    @Test
    void extractTokenShouldReturnTokenFromCookieWhenNoHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(JwtCookieService.COOKIE_NAME, "cookie-token"));

        String token = jwtCookieService.extractToken(request);

        assertEquals("cookie-token", token);
    }

    @Test
    void extractTokenShouldReturnNullWhenNoCookiesAndNoHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        String token = jwtCookieService.extractToken(request);

        assertNull(token);
    }

    @Test
    void extractTokenShouldReturnNullWhenCookieValueIsBlank() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(JwtCookieService.COOKIE_NAME, "   "));

        String token = jwtCookieService.extractToken(request);

        assertNull(token);
    }

    @Test
    void extractTokenShouldReturnNullWhenCookieNameDoesNotMatch() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("OTHER_COOKIE", "some-value"));

        String token = jwtCookieService.extractToken(request);

        assertNull(token);
    }

    @Test
    void extractTokenShouldPreferAuthorizationHeaderOverCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer header-token");
        request.setCookies(new Cookie(JwtCookieService.COOKIE_NAME, "cookie-token"));

        String token = jwtCookieService.extractToken(request);

        assertEquals("header-token", token);
    }
}

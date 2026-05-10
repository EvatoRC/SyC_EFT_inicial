package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @InjectMocks
    private AppointmentRestController appointmentRestController;

    // ── GET /api/appointments ──────────────────────────────────────────────────

    @Test
    void getAllShouldReturnOkWithAppointmentsWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        List<Map<String, Object>> appointments = List.of(Map.of("id", 10));

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.getAppointments("valid-token")).thenReturn(appointments);

        ResponseEntity<List<Map<String, Object>>> response = appointmentRestController.getAll(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(appointments, response.getBody());
    }

    @Test
    void getAllShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<List<Map<String, Object>>> response = appointmentRestController.getAll(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).getAppointments(any());
    }

    // ── POST /api/appointments ─────────────────────────────────────────────────

    @Test
    void createShouldReturnOkWithSavedAppointmentWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map<String, Object> appointment = Map.of("patientId", 1);
        Map<String, Object> saved = Map.of("id", 11, "patientId", 1);

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.createAppointment("valid-token", appointment)).thenReturn(saved);

        ResponseEntity<Map<String, Object>> response = appointmentRestController.create(request, appointment);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    @Test
    void createShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = appointmentRestController.create(request, Map.of());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).createAppointment(any(), any());
    }
}

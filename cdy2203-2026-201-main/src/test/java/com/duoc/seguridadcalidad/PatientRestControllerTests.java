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
class PatientRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @InjectMocks
    private PatientRestController patientRestController;

    // ── GET /api/patients ──────────────────────────────────────────────────────

    @Test
    void getAllShouldReturnOkWithPatientsWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        List<Map<String, Object>> patients = List.of(Map.of("id", 1, "name", "Luna"));

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.getPatients("valid-token")).thenReturn(patients);

        ResponseEntity<List<Map<String, Object>>> response = patientRestController.getAll(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(patients, response.getBody());
    }

    @Test
    void getAllShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<List<Map<String, Object>>> response = patientRestController.getAll(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).getPatients(any());
    }

    // ── POST /api/patients ─────────────────────────────────────────────────────

    @Test
    void createShouldReturnOkWithSavedPatientWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map<String, Object> patient = Map.of("name", "Rex");
        Map<String, Object> saved = Map.of("id", 2, "name", "Rex");

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.createPatient("valid-token", patient)).thenReturn(saved);

        ResponseEntity<Map<String, Object>> response = patientRestController.create(request, patient);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    @Test
    void createShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = patientRestController.create(request, Map.of());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).createPatient(any(), any());
    }
}

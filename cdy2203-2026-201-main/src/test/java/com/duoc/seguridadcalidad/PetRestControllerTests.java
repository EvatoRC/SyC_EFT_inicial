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
class PetRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @InjectMocks
    private PetRestController petRestController;

    // ── GET /api/pets ──────────────────────────────────────────────────────────

    @Test
    void getAllShouldReturnOkWithPets() {
        List<Map<String, Object>> pets = List.of(Map.of("id", 1, "name", "Rex"));
        when(backendService.getPets()).thenReturn(pets);

        ResponseEntity<List<Map<String, Object>>> response = petRestController.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(pets, response.getBody());
    }

    // ── GET /api/pets/available ────────────────────────────────────────────────

    @Test
    void getAvailableShouldReturnOkWithAvailablePets() {
        List<Map<String, Object>> pets = List.of(Map.of("id", 2, "status", "available"));
        when(backendService.getAvailablePets()).thenReturn(pets);

        ResponseEntity<List<Map<String, Object>>> response = petRestController.getAvailable();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(pets, response.getBody());
    }

    // ── GET /api/pets/search ───────────────────────────────────────────────────

    @Test
    void searchShouldReturnOkWithMatchingPets() {
        List<Map<String, Object>> pets = List.of(Map.of("id", 3, "species", "Dog"));
        when(backendService.searchPets("Dog", null, null, null, null)).thenReturn(pets);

        ResponseEntity<List<Map<String, Object>>> response = petRestController.search("Dog", null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(pets, response.getBody());
    }

    @Test
    void searchShouldReturnOkWithAllFilters() {
        List<Map<String, Object>> pets = List.of(Map.of("id", 4, "species", "Cat"));
        when(backendService.searchPets("Cat", "Female", "Santiago", 2, "available")).thenReturn(pets);

        ResponseEntity<List<Map<String, Object>>> response =
                petRestController.search("Cat", "Female", "Santiago", 2, "available");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // ── POST /api/pets ─────────────────────────────────────────────────────────

    @Test
    void createShouldReturnCreatedWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map<String, Object> pet = Map.of("name", "Buddy");
        Map<String, Object> saved = Map.of("id", 5, "name", "Buddy");

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.createPet("valid-token", pet)).thenReturn(saved);

        ResponseEntity<Map<String, Object>> response = petRestController.create(request, pet);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    @Test
    void createShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = petRestController.create(request, Map.of());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).createPet(any(), any());
    }

    // ── PUT /api/pets/{id} ─────────────────────────────────────────────────────

    @Test
    void updateShouldReturnOkWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map<String, Object> pet = Map.of("name", "Buddy Updated");
        Map<String, Object> updated = Map.of("id", 5, "name", "Buddy Updated");

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.updatePet("valid-token", 5, pet)).thenReturn(updated);

        ResponseEntity<Map<String, Object>> response = petRestController.update(5, request, pet);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
    }

    @Test
    void updateShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = petRestController.update(5, request, Map.of());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).updatePet(any(), any(), any());
    }

    // ── DELETE /api/pets/{id} ──────────────────────────────────────────────────

    @Test
    void deleteShouldReturnOkWhenTokenPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map<String, Object> deleted = Map.of("message", "Mascota eliminada exitosamente");

        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");
        when(backendService.deletePet("valid-token", 5)).thenReturn(deleted);

        ResponseEntity<Map<String, Object>> response = petRestController.delete(5, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(deleted, response.getBody());
    }

    @Test
    void deleteShouldReturnUnauthorizedWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = petRestController.delete(5, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).deletePet(any(), any());
    }
}

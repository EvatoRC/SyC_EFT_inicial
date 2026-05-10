package com.duoc.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private AppointmentController appointmentController;

    private Appointment appointment;

    @BeforeEach
    void setUp() {
        appointment = new Appointment();
        appointment.setId(1);
        appointment.setPatientId(10);
    }

    // ── createAppointment ────────────────────────────────────────────────────

    @Test
    void createAppointmentShouldReturnCreatedWhenValid() {
        when(patientRepository.existsById(10)).thenReturn(true);

        ResponseEntity<?> response = appointmentController.createAppointment(appointment);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(appointment, response.getBody());
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void createAppointmentShouldReturnBadRequestWhenPatientNotFound() {
        when(patientRepository.existsById(10)).thenReturn(false);

        ResponseEntity<?> response = appointmentController.createAppointment(appointment);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void createAppointmentShouldReturnBadRequestWhenPatientIdIsNull() {
        appointment.setPatientId(null);

        ResponseEntity<?> response = appointmentController.createAppointment(appointment);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void createAppointmentShouldReturnBadRequestWhenRepositoryThrows() {
        when(patientRepository.existsById(10)).thenReturn(true);
        doThrow(new RuntimeException("DB down")).when(appointmentRepository).save(appointment);

        ResponseEntity<?> response = appointmentController.createAppointment(appointment);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ── getAllAppointments ────────────────────────────────────────────────────

    @Test
    void getAllAppointmentsShouldReturnOkWithList() {
        List<Appointment> list = List.of(appointment);
        when(appointmentRepository.findAll()).thenReturn(list);

        ResponseEntity<Iterable<Appointment>> response = appointmentController.getAllAppointments();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(list, response.getBody());
    }

    @Test
    void getAllAppointmentsShouldReturnInternalServerErrorWhenRepositoryFails() {
        when(appointmentRepository.findAll()).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<Iterable<Appointment>> response = appointmentController.getAllAppointments();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── getAppointmentById ────────────────────────────────────────────────────

    @Test
    void getAppointmentByIdShouldReturnOkWhenFound() {
        when(appointmentRepository.findById(1)).thenReturn(Optional.of(appointment));

        ResponseEntity<Appointment> response = appointmentController.getAppointmentById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(appointment, response.getBody());
    }

    @Test
    void getAppointmentByIdShouldReturnNotFoundWhenMissing() {
        when(appointmentRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<Appointment> response = appointmentController.getAppointmentById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getAppointmentByIdShouldReturnInternalServerErrorWhenRepositoryFails() {
        when(appointmentRepository.findById(1)).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<Appointment> response = appointmentController.getAppointmentById(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── getAppointmentsForPatient ─────────────────────────────────────────────

    @Test
    void getAppointmentsForPatientShouldReturnOkWithList() {
        when(patientRepository.existsById(10)).thenReturn(true);
        when(appointmentRepository.findByPatientId(10)).thenReturn(List.of(appointment));

        ResponseEntity<List<Appointment>> response = appointmentController.getAppointmentsForPatient(10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, ((List<?>) response.getBody()).size());
    }

    @Test
    void getAppointmentsForPatientShouldReturnNotFoundWhenPatientMissing() {
        when(patientRepository.existsById(99)).thenReturn(false);

        ResponseEntity<List<Appointment>> response = appointmentController.getAppointmentsForPatient(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getAppointmentsForPatientShouldReturnInternalServerErrorWhenRepositoryFails() {
        when(patientRepository.existsById(10)).thenReturn(true);
        when(appointmentRepository.findByPatientId(10)).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<List<Appointment>> response = appointmentController.getAppointmentsForPatient(10);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ── updateAppointment ─────────────────────────────────────────────────────

    @Test
    void updateAppointmentShouldReturnOkWhenValid() {
        Appointment updated = new Appointment();
        updated.setPatientId(10);
        when(appointmentRepository.existsById(1)).thenReturn(true);
        when(patientRepository.existsById(10)).thenReturn(true);

        ResponseEntity<String> response = appointmentController.updateAppointment(1, updated);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Appointment updated successfully", response.getBody());
        verify(appointmentRepository).save(updated);
    }

    @Test
    void updateAppointmentShouldReturnNotFoundWhenAppointmentMissing() {
        when(appointmentRepository.existsById(99)).thenReturn(false);

        ResponseEntity<String> response = appointmentController.updateAppointment(99, appointment);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateAppointmentShouldReturnBadRequestWhenPatientNotFound() {
        Appointment updated = new Appointment();
        updated.setPatientId(99);
        when(appointmentRepository.existsById(1)).thenReturn(true);
        when(patientRepository.existsById(99)).thenReturn(false);

        ResponseEntity<String> response = appointmentController.updateAppointment(1, updated);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void updateAppointmentShouldReturnBadRequestWhenRepositoryThrows() {
        Appointment updated = new Appointment();
        updated.setPatientId(10);
        when(appointmentRepository.existsById(1)).thenReturn(true);
        when(patientRepository.existsById(10)).thenReturn(true);
        doThrow(new RuntimeException("DB down")).when(appointmentRepository).save(updated);

        ResponseEntity<String> response = appointmentController.updateAppointment(1, updated);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ── deleteAppointment ─────────────────────────────────────────────────────

    @Test
    void deleteAppointmentShouldReturnOkWhenExists() {
        when(appointmentRepository.existsById(1)).thenReturn(true);

        ResponseEntity<String> response = appointmentController.deleteAppointment(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Appointment deleted successfully", response.getBody());
        verify(appointmentRepository).deleteById(1);
    }

    @Test
    void deleteAppointmentShouldReturnNotFoundWhenMissing() {
        when(appointmentRepository.existsById(99)).thenReturn(false);

        ResponseEntity<String> response = appointmentController.deleteAppointment(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteAppointmentShouldReturnInternalServerErrorWhenRepositoryFails() {
        when(appointmentRepository.existsById(1)).thenReturn(true);
        doThrow(new RuntimeException("DB down")).when(appointmentRepository).deleteById(1);

        ResponseEntity<String> response = appointmentController.deleteAppointment(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}

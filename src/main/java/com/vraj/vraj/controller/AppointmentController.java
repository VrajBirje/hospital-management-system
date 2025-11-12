package com.vraj.vraj.controller;

import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.vraj.vraj.models.Appointment;
import com.vraj.vraj.services.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// Import exceptions for token handling
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;
    
    @GetMapping()
    @PreAuthorize("hasAuthority('APPOINTMENT_VIEW')")
    public Page<Appointment> getAppointments(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "5") int size) {
        System.out.println("Fetching appointments - Page: " + page + ", Size: " + size);
        return appointmentService.getAllAppointments(page, size);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('APPOINTMENT_VIEW')")
    public Appointment getAppointmentById(@PathVariable Long id) {
        System.out.println("Fetching appointment with ID: " + id);
        return appointmentService.getAppointmentById(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APPOINTMENT_EDIT')")
    public Appointment createAppointment(@RequestBody Appointment appointment) {
        System.out.println("Creating appointment: " + appointment);
        return appointmentService.createAppointment(appointment);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('APPOINTMENT_EDIT')")
    public Appointment updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        System.out.println("Updating appointment with ID " + id + ": " + appointment);
        return appointmentService.updateAppointment(id, appointment);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('APPOINTMENT_EDIT')")
    public ResponseEntity<Map<String, Object>> deleteAppointment(@PathVariable Long id) {
        System.out.println("Deleting appointment with ID: " + id);
        
        appointmentService.deleteAppointment(id);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", HttpStatus.OK.value());
        response.put("message", "Appointment with ID " + id + " has been deleted successfully");
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    // Exception handlers
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAuthorizationException(AccessDeniedException ex) {
        return createErrorResponse(HttpStatus.FORBIDDEN, "Access Denied", "You don't have permission to access this resource", ex.getMessage());
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientAuthenticationException(InsufficientAuthenticationException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication Required", "Valid authentication token is required", "Missing or invalid authentication header");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(BadCredentialsException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid Credentials", "The provided credentials are invalid", ex.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(AuthenticationException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication Failed", "Authentication failed for the provided credentials", ex.getMessage());
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwtException(ExpiredJwtException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Token Expired", "Your authentication token has expired", "Please refresh your token or login again");
    }

    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJwtException(MalformedJwtException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid Token", "The authentication token is malformed or invalid", "Please provide a valid token");
    }

    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<Map<String, Object>> handleSignatureException(SignatureException ex) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid Token Signature", "The authentication token signature is invalid", "Token may have been tampered with");
    }

    private ResponseEntity<Map<String, Object>> createErrorResponse(
            HttpStatus status, String error, String message, String details) {
        
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", status.value());
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        errorResponse.put("details", details);
        
        return new ResponseEntity<>(errorResponse, status);
    }
}
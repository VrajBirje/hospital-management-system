package com.vraj.vraj.controller;

import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.vraj.vraj.models.Patient;
import com.vraj.vraj.services.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// Import additional exceptions for token handling
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;
    
    @GetMapping()
    @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public Page<Patient> getPatients(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "5") int size) {
        System.out.println("Fetching patients ");
        return patientService.getAllPatients(page,size);
    }
    
    @GetMapping("/{id}")
    // @PreAuthorize("hasAuthority('PATIENT_VIEW')")
    public Patient getPatientById(@PathVariable Long id) {
        System.out.println("Fetching patient with ID: " + id);
        return patientService.getPatientById(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PATIENT_EDIT')")
    public Patient createPatient(@RequestBody Patient patient) {
        System.out.println("Creating patient: " + patient);
        return patientService.createPatient(patient);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PATIENT_EDIT')")
    public Patient updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
        System.out.println("Updating patient: " + patient);
        return patientService.updatePatient(id,patient);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PATIENT_EDIT')")
    public ResponseEntity<Map<String, Object>> deletePatient(@PathVariable Long id) {
    System.out.println("Deleting patient with ID: " + id);
    
    patientService.deletePatient(id);

    // Create a response message
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("status", HttpStatus.OK.value());
    response.put("message", "Patient with ID " + id + " has been deleted successfully");
    response.put("timestamp", LocalDateTime.now());

    return ResponseEntity.ok(response);
}

    // Handle authorization errors (insufficient permissions)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAuthorizationException(AccessDeniedException ex) {
        return createErrorResponse(
            HttpStatus.FORBIDDEN,
            "Access Denied",
            "You don't have permission to access this resource",
            ex.getMessage()
        );
    }

    // Handle invalid or missing authentication token
    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientAuthenticationException(InsufficientAuthenticationException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Authentication Required",
            "Valid authentication token is required",
            "Missing or invalid authentication header"
        );
    }

    // Handle bad credentials (invalid username/password during login)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(BadCredentialsException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Invalid Credentials",
            "The provided credentials are invalid",
            ex.getMessage()
        );
    }

    // Handle general authentication failures
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(AuthenticationException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Authentication Failed",
            "Authentication failed for the provided credentials",
            ex.getMessage()
        );
    }

    // Handle expired JWT tokens
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwtException(ExpiredJwtException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Token Expired",
            "Your authentication token has expired",
            "Please refresh your token or login again"
        );
    }

    // Handle malformed JWT tokens
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJwtException(MalformedJwtException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Invalid Token",
            "The authentication token is malformed or invalid",
            "Please provide a valid token"
        );
    }

    // Handle invalid JWT signatures
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<Map<String, Object>> handleSignatureException(SignatureException ex) {
        return createErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Invalid Token Signature",
            "The authentication token signature is invalid",
            "Token may have been tampered with"
        );
    }

    // Helper method to create consistent error responses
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
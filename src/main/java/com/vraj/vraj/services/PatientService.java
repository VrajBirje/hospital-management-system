package com.vraj.vraj.services;

import com.vraj.vraj.models.Patient;
import com.vraj.vraj.repository.PatientRepository;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework. data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class PatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    @Autowired
    private PatientRepository patientRepository;

    public Page<Patient> getAllPatients(int page, int size) {
        try {
            System.out.println("Fetching all patients in service layer");
            Pageable pageable = PageRequest.of(page, size);
            return patientRepository.findAll(pageable);
        } catch (Exception e) {
            System.err.println("Error fetching patients: " + e.getMessage());
            return null;
        }
    }

    public Patient getPatientById(Long id) {
        try {
            System.out.println("Fetching patient with ID: " + id);
            Optional<Patient> patient = patientRepository.findById(id);
            return patient.orElse(null);
        } catch (Exception e) {
            logger.error("An Error {} occurred while fetching patient with id {}", e.getMessage(), id);
            System.err.println("Error fetching patient: " + e.getMessage());
            return null;
        }
    }

    public Patient createPatient(Patient patient) {
        try {
            patientRepository.save(patient);
            System.out.println("Creating patient in service layer: " + patient);
            return patient;
        } catch (Exception e) {
            System.err.println("Error creating patient: " + e.getMessage());
            return null;
        }
    }

    public Patient updatePatient(Long id, Patient updatedPatient) {
        try {
            Optional<Patient> existingPatientOpt = patientRepository.findById(id);
            if (!existingPatientOpt.isPresent()) {
                System.err.println("Patient with ID " + id + " not found.");
                return null;
            }
            Patient existingPatient = existingPatientOpt.get();
            existingPatient.setName(updatedPatient.getName());
            existingPatient.setAge(updatedPatient.getAge());
            existingPatient.setGender(updatedPatient.getGender());
            Patient savedPatient = patientRepository.save(existingPatient);
            System.out.println("Updating patient in service layer: " + savedPatient);
            return savedPatient;
        } catch (Exception e) {
            System.err.println("Error updating patient: " + e.getMessage());
            return null;
        }
    }

    public void deletePatient(Long id) {
        try {
            logger.info("Deleting patient with ID: {}", id);
            patientRepository.deleteById(id);
            System.out.println("Deleting patient with ID: " + id);
        } catch (Exception e) {
            System.err.println("Error deleting patient: " + e.getMessage());
        }
    }

}

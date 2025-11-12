package com.vraj.vraj.services;

import com.vraj.vraj.models.Doctor;
import com.vraj.vraj.repository.DoctorRepository;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class DoctorService {

    private static final Logger logger = LoggerFactory.getLogger(DoctorService.class);

    @Autowired
    private DoctorRepository doctorRepository;

    public Page<Doctor> getAllDoctors(int page, int size) {
        try {
            System.out.println("Fetching all doctors in service layer");
            Pageable pageable = PageRequest.of(page, size);
            return doctorRepository.findAll(pageable);
        } catch (Exception e) {
            logger.error("Error fetching doctors: {}", e.getMessage());
            return Page.empty();
        }
    }

    public Doctor getDoctorById(Long id) {
        try {
            System.out.println("Fetching doctor with ID: " + id);
            Optional<Doctor> doctor = doctorRepository.findById(id);
            return doctor.orElse(null);
        } catch (Exception e) {
            logger.error("Error fetching doctor with ID {}: {}", id, e.getMessage());
            return null;
        }
    }

    public Doctor createDoctor(Doctor doctor) {
        try {
            Doctor saved = doctorRepository.save(doctor);
            System.out.println("Creating doctor in service layer: " + saved);
            return saved;
        } catch (Exception e) {
            logger.error("Error creating doctor: {}", e.getMessage());
            return null;
        }
    }

    public Doctor updateDoctor(Long id, Doctor updatedDoctor) {
        try {
            Optional<Doctor> existingDoctorOpt = doctorRepository.findById(id);
            if (!existingDoctorOpt.isPresent()) {
                logger.warn("Doctor with ID {} not found.", id);
                return null;
            }
            Doctor existingDoctor = existingDoctorOpt.get();
            existingDoctor.setName(updatedDoctor.getName());
            existingDoctor.setSpeciality(updatedDoctor.getSpeciality());
            Doctor savedDoctor = doctorRepository.save(existingDoctor);
            System.out.println("Updating doctor in service layer: " + savedDoctor);
            return savedDoctor;
        } catch (Exception e) {
            logger.error("Error updating doctor: {}", e.getMessage());
            return null;
        }
    }

    public void deleteDoctor(Long id) {
        try {
            doctorRepository.deleteById(id);
            System.out.println("Deleting doctor with ID: " + id);
        } catch (Exception e) {
            logger.error("Error deleting doctor with ID {}: {}", id, e.getMessage());
        }
    }
}

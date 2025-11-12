package com.vraj.vraj.services;

import com.vraj.vraj.models.Appointment;
import com.vraj.vraj.repository.AppointmentRepository;
import com.vraj.vraj.repository.DoctorRepository;
import com.vraj.vraj.repository.PatientRepository;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    public Page<Appointment> getAllAppointments(int page, int size) {
        try {
            System.out.println("Fetching all appointments in service layer");
            Pageable pageable = PageRequest.of(page, size);
            return appointmentRepository.findAll(pageable);
        } catch (Exception e) {
            logger.error("Error fetching appointments: {}", e.getMessage());
            return Page.empty();
        }
    }

    public Appointment getAppointmentById(Long id) {
        try {
            System.out.println("Fetching appointment with ID: " + id);
            Optional<Appointment> appointment = appointmentRepository.findById(id);
            return appointment.orElse(null);
        } catch (Exception e) {
            logger.error("Error fetching appointment with ID {}: {}", id, e.getMessage());
            return null;
        }
    }

    public Appointment createAppointment(Appointment appointment) {
        try {
            // Validate that patient and doctor exist
            if (!patientRepository.existsById(appointment.getPatientId())) {
                logger.warn("Patient with ID {} does not exist", appointment.getPatientId());
                throw new IllegalArgumentException("Patient with ID " + appointment.getPatientId() + " does not exist");
            }
            
            if (!doctorRepository.existsById(appointment.getDoctorId())) {
                logger.warn("Doctor with ID {} does not exist", appointment.getDoctorId());
                throw new IllegalArgumentException("Doctor with ID " + appointment.getDoctorId() + " does not exist");
            }

            Appointment saved = appointmentRepository.save(appointment);
            System.out.println("Creating appointment in service layer: " + saved);
            return saved;
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating appointment: {}", e.getMessage());
            throw e; // Re-throw to let controller handle it
        } catch (Exception e) {
            logger.error("Error creating appointment: {}", e.getMessage());
            return null;
        }
    }

    public Appointment updateAppointment(Long id, Appointment updatedAppointment) {
        try {
            // Validate that patient and doctor exist
            if (!patientRepository.existsById(updatedAppointment.getPatientId())) {
                logger.warn("Patient with ID {} does not exist", updatedAppointment.getPatientId());
                throw new IllegalArgumentException("Patient with ID " + updatedAppointment.getPatientId() + " does not exist");
            }
            
            if (!doctorRepository.existsById(updatedAppointment.getDoctorId())) {
                logger.warn("Doctor with ID {} does not exist", updatedAppointment.getDoctorId());
                throw new IllegalArgumentException("Doctor with ID " + updatedAppointment.getDoctorId() + " does not exist");
            }

            Optional<Appointment> existingOpt = appointmentRepository.findById(id);
            if (!existingOpt.isPresent()) {
                logger.warn("Appointment with ID {} not found.", id);
                return null;
            }
            Appointment existing = existingOpt.get();
            existing.setPatientId(updatedAppointment.getPatientId());
            existing.setDoctorId(updatedAppointment.getDoctorId());
            existing.setDate(updatedAppointment.getDate());
            Appointment saved = appointmentRepository.save(existing);
            System.out.println("Updating appointment in service layer: " + saved);
            return saved;
        } catch (IllegalArgumentException e) {
            logger.error("Validation error updating appointment: {}", e.getMessage());
            throw e; // Re-throw to let controller handle it
        } catch (Exception e) {
            logger.error("Error updating appointment: {}", e.getMessage());
            return null;
        }
    }

    public void deleteAppointment(Long id) {
        try {
            appointmentRepository.deleteById(id);
            System.out.println("Deleting appointment with ID: " + id);
        } catch (Exception e) {
            logger.error("Error deleting appointment with ID {}: {}", id, e.getMessage());
        }
    }
}
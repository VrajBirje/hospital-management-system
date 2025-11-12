package com.vraj.vraj.services;

import com.vraj.vraj.models.Bill;
import com.vraj.vraj.repository.BillRepository;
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
public class BillService {

    private static final Logger logger = LoggerFactory.getLogger(BillService.class);

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private PatientRepository patientRepository;

    // Get all bills with pagination
    public Page<Bill> getAllBills(int page, int size) {
        try {
            System.out.println("Fetching all bills in service layer");
            Pageable pageable = PageRequest.of(page, size);
            return billRepository.findAll(pageable);
        } catch (Exception e) {
            logger.error("Error fetching bills: {}", e.getMessage());
            return Page.empty();
        }
    }

    // Get bill by ID
    public Bill getBillById(Long id) {
        try {
            System.out.println("Fetching bill with ID: " + id);
            Optional<Bill> bill = billRepository.findById(id);
            return bill.orElse(null);
        } catch (Exception e) {
            logger.error("Error fetching bill with ID {}: {}", id, e.getMessage());
            return null;
        }
    }

    // Create a new bill
    public Bill createBill(Bill bill) {
        try {
            // Validate that patient exists
            if (!patientRepository.existsById(bill.getPatientId())) {
                logger.warn("Patient with ID {} does not exist", bill.getPatientId());
                throw new IllegalArgumentException("Patient with ID " + bill.getPatientId() + " does not exist");
            }

            Bill saved = billRepository.save(bill);
            System.out.println("Creating bill in service layer: " + saved);
            return saved;
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating bill: {}", e.getMessage());
            throw e; // Re-throw to let controller handle it
        } catch (Exception e) {
            logger.error("Error creating bill: {}", e.getMessage());
            return null;
        }
    }

    // Update an existing bill
    public Bill updateBill(Long id, Bill updatedBill) {
        try {
            // Validate that patient exists
            if (!patientRepository.existsById(updatedBill.getPatientId())) {
                logger.warn("Patient with ID {} does not exist", updatedBill.getPatientId());
                throw new IllegalArgumentException("Patient with ID " + updatedBill.getPatientId() + " does not exist");
            }

            Optional<Bill> existingOpt = billRepository.findById(id);
            if (!existingOpt.isPresent()) {
                logger.warn("Bill with ID {} not found.", id);
                return null;
            }
            Bill existing = existingOpt.get();
            existing.setPatientId(updatedBill.getPatientId());
            existing.setAmount(updatedBill.getAmount());
            Bill saved = billRepository.save(existing);
            System.out.println("Updating bill in service layer: " + saved);
            return saved;
        } catch (IllegalArgumentException e) {
            logger.error("Validation error updating bill: {}", e.getMessage());
            throw e; // Re-throw to let controller handle it
        } catch (Exception e) {
            logger.error("Error updating bill: {}", e.getMessage());
            return null;
        }
    }

    // Delete a bill
    public void deleteBill(Long id) {
        try {
            billRepository.deleteById(id);
            System.out.println("Deleting bill with ID: " + id);
        } catch (Exception e) {
            logger.error("Error deleting bill with ID {}: {}", id, e.getMessage());
        }
    }
}
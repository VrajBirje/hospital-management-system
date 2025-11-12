package com.vraj.vraj.config;

import com.vraj.vraj.models.Permission;
import com.vraj.vraj.models.Role;
import com.vraj.vraj.repository.PermissionRepository;
import com.vraj.vraj.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Override
    public void run(String... args) throws Exception {
        createPermissionsAndRoles();
    }
    
    private void createPermissionsAndRoles() {
        // Create permissions
        Permission patientView = createPermissionIfNotFound("PATIENT_VIEW", "View patient records");
        Permission patientEdit = createPermissionIfNotFound("PATIENT_EDIT", "Edit patient records");
        Permission doctorView = createPermissionIfNotFound("DOCTOR_VIEW", "View doctor records");
        Permission doctorEdit = createPermissionIfNotFound("DOCTOR_EDIT", "Edit doctor records");
        Permission appointmentView = createPermissionIfNotFound("APPOINTMENT_VIEW", "View appointments");
        Permission appointmentEdit = createPermissionIfNotFound("APPOINTMENT_EDIT", "Edit appointments");
        Permission billView = createPermissionIfNotFound("BILL_VIEW", "View bills");
        Permission billEdit = createPermissionIfNotFound("BILL_EDIT", "Edit bills");
        
        // Create roles with permissions
        createRoleIfNotFound("ROLE_ADMIN", "Administrator", 
            new HashSet<>(Arrays.asList(patientView, patientEdit, doctorView, doctorEdit, 
                                       appointmentView, appointmentEdit, billView, billEdit)));
        
        createRoleIfNotFound("ROLE_DOCTOR", "Doctor", 
            new HashSet<>(Arrays.asList(patientView, patientEdit, appointmentView, appointmentEdit)));
        
        createRoleIfNotFound("ROLE_USER", "User", 
            new HashSet<>(Arrays.asList(patientView, appointmentView, billView)));
    }
    
    private Permission createPermissionIfNotFound(String name, String description) {
        return permissionRepository.findByName(name)
                .orElseGet(() -> permissionRepository.save(new Permission(null, name, description)));
    }
    
    private void createRoleIfNotFound(String name, String description, Set<Permission> permissions) {
        roleRepository.findByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            role.setDescription(description);
            role.setPermissions(permissions);
            return roleRepository.save(role);
        });
    }
}
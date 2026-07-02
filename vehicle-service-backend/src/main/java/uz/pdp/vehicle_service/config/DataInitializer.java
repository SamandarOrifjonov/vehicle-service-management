package uz.pdp.vehicle_service.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.entity.Role;
import uz.pdp.vehicle_service.entity.ServiceType;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.repository.ServiceTypeRepository;
import uz.pdp.vehicle_service.repository.UserRepository;

/**
 * Creates initial data on first application startup:
 * - 1 administrator
 * - 5 mechanics (each responsible for a specific service)
 * - 5 service types (each assigned to its mechanic)
 *
 * Each block is checked INDEPENDENTLY — if one already exists,
 * others can still be created.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 1. Administrator (create if not exists)
        getOrCreate("System Administrator", "admin@vehicle.uz", "admin123", Role.ADMIN);

        // 2. Mechanics (create each if not exists)
        User oilMech     = getOrCreate("Akmal Oil Specialist",        "moy@vehicle.uz",      "mechanic123", Role.MECHANIC);
        User brakeMech   = getOrCreate("Bobur Brake Specialist",      "tormoz@vehicle.uz",   "mechanic123", Role.MECHANIC);
        User diagMech    = getOrCreate("Davron Diagnostics Specialist","diag@vehicle.uz",     "mechanic123", Role.MECHANIC);
        User wheelMech   = getOrCreate("Eldor Wheel Specialist",      "gildirak@vehicle.uz", "mechanic123", Role.MECHANIC);
        User acMech      = getOrCreate("Farrux AC Specialist",        "kond@vehicle.uz",     "mechanic123", Role.MECHANIC);

        // 3. Service types (create each if not exists, with assigned mechanic)
        createServiceIfMissing("Oil Change",
                "Engine oil and filter replacement", "250000", oilMech);
        createServiceIfMissing("Brake System Repair",
                "Brake pad and disc inspection/replacement", "500000", brakeMech);
        createServiceIfMissing("Computer Diagnostics",
                "Full electronic diagnostics", "150000", diagMech);
        createServiceIfMissing("Wheel Balancing",
                "Balancing all 4 wheels", "120000", wheelMech);
        createServiceIfMissing("AC Recharge",
                "Freon refill and system inspection", "300000", acMech);
    }

    /** Finds user by email, creates if not found */
    private User getOrCreate(String fullName, String email, String password, Role role) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            user.setActive(true);
            return userRepository.save(user);
        });
    }

    /** Checks by service name, creates if not found */
    private void createServiceIfMissing(String name, String desc, String price, User mechanic) {
        if (!serviceTypeRepository.existsByName(name)) {
            ServiceType t = new ServiceType();
            t.setName(name);
            t.setDescription(desc);
            t.setBasePrice(new BigDecimal(price));
            t.setDefaultMechanic(mechanic);
            serviceTypeRepository.save(t);
        }
    }
}

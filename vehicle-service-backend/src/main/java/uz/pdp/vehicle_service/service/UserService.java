package uz.pdp.vehicle_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.CreateStaffRequest;
import uz.pdp.vehicle_service.dto.RegisterRequest;
import uz.pdp.vehicle_service.entity.Role;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerCustomer(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException(
                    "This email is already registered: " + req.getEmail());
        }
        return save(req.getFullName(), req.getEmail(), req.getPassword(), Role.CUSTOMER);
    }

    @Transactional
    public User createStaff(CreateStaffRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException(
                    "This email is already registered: " + req.getEmail());
        }
        if (req.getRole() == Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Please select MECHANIC role to create a mechanic");
        }
        return save(req.getFullName(), req.getEmail(), req.getPassword(), req.getRole());
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        return userRepository.findByEmail(email)
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPassword()));
    }

    @Transactional(readOnly = true)
    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> getMechanics() {
        return userRepository.findAllByRole(Role.MECHANIC);
    }

    private User save(String fullName, String email, String password, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }
}

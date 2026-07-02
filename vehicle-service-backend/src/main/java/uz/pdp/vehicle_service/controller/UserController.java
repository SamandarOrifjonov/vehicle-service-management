package uz.pdp.vehicle_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.CreateStaffRequest;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** All users — ADMIN only */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAll() {
        return userService.getAll();
    }

    /** List of mechanics — for order assignment */
    @GetMapping("/mechanics")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getMechanics() {
        return userService.getMechanics();
    }

    /** Create new mechanic — ADMIN only */
    @PostMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createStaff(@Valid @RequestBody CreateStaffRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createStaff(req));
    }
}

package uz.pdp.vehicle_service.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.LoginRequest;
import uz.pdp.vehicle_service.dto.LoginResponse;
import uz.pdp.vehicle_service.dto.RegisterRequest;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.security.JwtService;
import uz.pdp.vehicle_service.service.UserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        return userService.authenticate(req.getEmail(), req.getPassword())
                .map(u -> ResponseEntity.ok((Object) buildResponse(u)))
                .orElseGet(() -> ResponseEntity.status(401)
                        .body(Map.of("message", "Invalid email or password")));
    }

    /** Customer registration — returns token immediately */
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest req) {
        User user = userService.registerCustomer(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildResponse(user));
    }

    private LoginResponse buildResponse(User u) {
        String token = jwtService.generateToken(u);
        return new LoginResponse(token, u.getId(), u.getFullName(), u.getEmail(), u.getRole().name());
    }
}

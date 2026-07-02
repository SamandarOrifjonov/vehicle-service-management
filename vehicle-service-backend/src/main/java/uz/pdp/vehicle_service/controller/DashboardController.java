package uz.pdp.vehicle_service.controller;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // ADMIN: overall statistics
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> getStats() {
        return dashboardService.getStats();
    }
}

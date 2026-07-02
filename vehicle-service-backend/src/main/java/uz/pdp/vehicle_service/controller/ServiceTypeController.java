package uz.pdp.vehicle_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.vehicle_service.dto.ServiceTypeRequest;
import uz.pdp.vehicle_service.entity.ServiceType;
import uz.pdp.vehicle_service.service.ServiceTypeService;

import java.util.List;

@RestController
@RequestMapping("/api/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    @GetMapping
    public List<ServiceType> getAll() {
        return serviceTypeService.getAll();
    }

    @GetMapping("/{id}")
    public ServiceType getById(@PathVariable Long id) {
        return serviceTypeService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceType> create(@Valid @RequestBody ServiceTypeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceTypeService.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ServiceType update(@PathVariable Long id, @Valid @RequestBody ServiceTypeRequest req) {
        return serviceTypeService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

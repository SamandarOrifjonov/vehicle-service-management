package uz.pdp.vehicle_service.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.ServiceTypeRequest;
import uz.pdp.vehicle_service.entity.Role;
import uz.pdp.vehicle_service.entity.ServiceType;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.repository.ServiceTypeRepository;
import uz.pdp.vehicle_service.repository.UserRepository;

/**
 * Business logic for service types.
 * Each service type can have a default assigned mechanic.
 */
@Service
@RequiredArgsConstructor
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ServiceType> getAll() {
        return serviceTypeRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public ServiceType getById(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Service type not found, ID: " + id));
    }

    @Transactional
    public ServiceType create(ServiceTypeRequest req) {
        if (serviceTypeRepository.existsByName(req.getName())) {
            throw new IllegalArgumentException(
                    "Service type with this name already exists: " + req.getName());
        }
        ServiceType type = new ServiceType();
        type.setName(req.getName());
        type.setDescription(req.getDescription());
        type.setBasePrice(req.getBasePrice());
        type.setDefaultMechanic(resolveMechanic(req.getDefaultMechanicId()));
        return serviceTypeRepository.save(type);
    }

    @Transactional
    public ServiceType update(Long id, ServiceTypeRequest req) {
        ServiceType type = getById(id);
        type.setName(req.getName());
        type.setDescription(req.getDescription());
        type.setBasePrice(req.getBasePrice());
        type.setDefaultMechanic(resolveMechanic(req.getDefaultMechanicId()));
        return serviceTypeRepository.save(type);
    }

    @Transactional
    public void delete(Long id) {
        if (!serviceTypeRepository.existsById(id)) {
            throw new NoSuchElementException("Service type not found, ID: " + id);
        }
        serviceTypeRepository.deleteById(id);
    }

    /**
     * Resolves mechanic by ID and verifies they actually have the MECHANIC role.
     * Returns null if mechanicId is null (mechanic is optional).
     */
    private User resolveMechanic(Long mechanicId) {
        if (mechanicId == null) return null;
        User mechanic = userRepository.findById(mechanicId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Mechanic not found, ID: " + mechanicId));
        if (mechanic.getRole() != Role.MECHANIC) {
            throw new IllegalArgumentException(
                    "Selected user is not a mechanic: " + mechanic.getFullName());
        }
        return mechanic;
    }
}

package uz.pdp.vehicle_service.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.VehicleRequest;
import uz.pdp.vehicle_service.dto.VehicleResponse;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.entity.Vehicle;
import uz.pdp.vehicle_service.repository.UserRepository;
import uz.pdp.vehicle_service.repository.VehicleRepository;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    private VehicleResponse toDto(Vehicle v) {
        return new VehicleResponse(
                v.getId(),
                v.getCustomer().getId(),
                v.getBrand(),
                v.getModel(),
                v.getLicensePlate(),
                v.getYear(),
                v.getColor()
        );
    }

    @Transactional
    public VehicleResponse addVehicle(VehicleRequest req) {
        if (vehicleRepository.existsByLicensePlate(req.getLicensePlate())) {
            throw new IllegalArgumentException(
                    "This license plate is already registered: " + req.getLicensePlate());
        }
        User customer = userRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Customer not found, ID: " + req.getCustomerId()));

        Vehicle vehicle = new Vehicle();
        vehicle.setCustomer(customer);
        vehicle.setBrand(req.getBrand());
        vehicle.setModel(req.getModel());
        vehicle.setLicensePlate(req.getLicensePlate().toUpperCase().trim());
        vehicle.setYear(req.getYear());
        vehicle.setColor(req.getColor());

        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getByCustomer(Long customerId) {
        return vehicleRepository.findByCustomerIdOrderByIdDesc(customerId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getAll() {
        return vehicleRepository.findAll()
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest req) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found, ID: " + id));
        if (!vehicle.getLicensePlate().equals(req.getLicensePlate())
                && vehicleRepository.existsByLicensePlate(req.getLicensePlate())) {
            throw new IllegalArgumentException(
                    "This license plate is already taken: " + req.getLicensePlate());
        }
        vehicle.setBrand(req.getBrand());
        vehicle.setModel(req.getModel());
        vehicle.setLicensePlate(req.getLicensePlate().toUpperCase().trim());
        vehicle.setYear(req.getYear());
        vehicle.setColor(req.getColor());
        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new NoSuchElementException("Vehicle not found, ID: " + id);
        }
        vehicleRepository.deleteById(id);
    }
}

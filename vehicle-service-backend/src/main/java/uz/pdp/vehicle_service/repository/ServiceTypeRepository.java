package uz.pdp.vehicle_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.vehicle_service.entity.ServiceType;

import java.util.List;

public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {

    boolean existsByName(String name);

    List<ServiceType> findAllByOrderByNameAsc();
}

package ua.edu.krnu.javatech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.krnu.javatech.model.HealthCheck;

import java.util.List;

public interface HealthCheckRepository extends JpaRepository<HealthCheck, Long> {

    List<HealthCheck> findByEndpoint_IdOrderByCheckedAtDesc(Long endpointId);

    void deleteByEndpoint_Id(Long endpointId);
}
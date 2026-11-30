package ua.edu.krnu.javatech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.krnu.javatech.model.EndpointStatus;
import ua.edu.krnu.javatech.model.ServiceEndpoint;

import java.util.List;

public interface ServiceEndpointRepository extends JpaRepository<ServiceEndpoint, Long> {

    List<ServiceEndpoint> findByStatusOrderByIdAsc(EndpointStatus status);
}
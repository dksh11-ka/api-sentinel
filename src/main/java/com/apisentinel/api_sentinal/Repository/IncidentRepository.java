package com.apisentinel.api_sentinal.Repository;

import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findByEndpoint_IdAndStatus(
            Long endpointId, IncidentStatus status
    );
    List<Incident> findAllByEndpoint_User_Email(String email);

    Optional<Incident> findByIdAndEndpoint_User_Email(Long id,String email);

    List<Incident> findAllByEndpoint_IdAndEndpoint_User_Email(Long endpointId,String email);

    Long countByEndpoint_User_EmailAndStatus(
            String email, IncidentStatus status);


}

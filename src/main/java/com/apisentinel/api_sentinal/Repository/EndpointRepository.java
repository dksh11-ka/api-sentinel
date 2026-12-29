package com.apisentinel.api_sentinal.Repository;

import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.EndpointStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EndpointRepository extends JpaRepository<Endpoint,Long> {
    Optional<Endpoint> findByIdAndUser_Email(Long id, String email);

    List<Endpoint> findAllByUser_Email(String email);
    List<Endpoint> findAllByIsActiveTrue();
    @Query("SELECT e.user.email FROM Endpoint e WHERE e.id = :endpointId")
    Optional<String> findOwnerEmailByEndpointId(
            @Param("endpointId") Long endpointId
    );

    Long countByUser_Email(String email);
    Long countByUser_EmailAndStatus(String email, EndpointStatus status);
    Long countByUser_EmailAndIsActive(String email,boolean isActive);

}

package com.apisentinel.api_sentinal.Repository;

import com.apisentinel.api_sentinal.Entity.Endpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EndpointRepository extends JpaRepository<Endpoint,Long> {
    Optional<Endpoint> findByIdAndUser_Email(Long id, String email);

    List<Endpoint> findAllByUser_Email(String email);
    List<Endpoint> findAllByIsActiveTrue();

}

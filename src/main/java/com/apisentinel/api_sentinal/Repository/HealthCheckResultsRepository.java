package com.apisentinel.api_sentinal.Repository;

import com.apisentinel.api_sentinal.Entity.HealthCheckResults;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthCheckResultsRepository extends JpaRepository<HealthCheckResults,Long> {
    List<HealthCheckResults> findByEndpoint_Id(Long id);
}

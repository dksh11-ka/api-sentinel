package com.apisentinel.api_sentinal.Repository;

import com.apisentinel.api_sentinal.Entity.HealthCheckResults;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HealthCheckResultsRepository
        extends JpaRepository<HealthCheckResults, Long> {

    List<HealthCheckResults> findByEndpoint_Id(Long id);

    List<HealthCheckResults> findByEndpoint_IdAndEndpoint_User_Email(
            Long endpointId, String email);

    @Query("""
            SELECT
                COUNT(h) AS totalChecks,
                SUM(CASE WHEN h.success = true THEN 1 ELSE 0 END) AS successfulChecks,
                SUM(CASE WHEN h.success = false THEN 1 ELSE 0 END) AS failedChecks,
                AVG(CASE WHEN h.success = true THEN h.responseTime ELSE NULL END) AS averageResponseTime
            FROM HealthCheckResults h
            WHERE h.endpoint.id = :endpointId
            AND h.checkedOn >= :startTime
            """)
    HealthCheckAnalyticsProjection getAnalytics(
            @Param("endpointId") Long endpointId,
            @Param("startTime") LocalDateTime startTime
    );
    Long countByEndpoint_User_Email(String email);
    Long countByEndpoint_User_EmailAndSuccess(String email, boolean success);
}
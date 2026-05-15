package com.loghub.repository;

import com.loghub.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {

    List<Log> findByApplicationId(Long applicationId);

    @Query("""
        SELECT l FROM Log l
        WHERE (:appId IS NULL OR l.application.id = :appId)
          AND (:from IS NULL OR l.timestamp >= :from)
          AND (:to IS NULL OR l.timestamp <= :to)
        ORDER BY l.timestamp DESC
    """)
    List<Log> findByFilters(
            @Param("appId") Long appId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}

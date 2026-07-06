package com.phishingdetector.repository;

import com.phishingdetector.entity.ScanRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScanRepository extends JpaRepository<ScanRecord, Long> {
    
    List<ScanRecord> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(s) FROM ScanRecord s")
    long countAllScans();

    @Query("SELECT COUNT(s) FROM ScanRecord s WHERE s.riskLevel = 'HIGH' OR s.riskLevel = 'MEDIUM'")
    long countThreats();

    @Query("SELECT AVG(s.riskScore) FROM ScanRecord s")
    Double getAverageRiskScore();

    @Query("SELECT COUNT(s) FROM ScanRecord s WHERE s.inputType = 'URL'")
    long countUrlScans();

    @Query("SELECT COUNT(s) FROM ScanRecord s WHERE s.inputType = 'EMAIL'")
    long countEmailScans();
}

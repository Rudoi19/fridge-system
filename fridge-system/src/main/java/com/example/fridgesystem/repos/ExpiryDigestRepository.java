package com.example.fridgesystem.repos;

import com.example.fridgesystem.models.ExpiryDigest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpiryDigestRepository extends JpaRepository<ExpiryDigest, Long> {
    boolean existsByUser_IdAndForDate(Long userId, java.time.LocalDate forDate);
}

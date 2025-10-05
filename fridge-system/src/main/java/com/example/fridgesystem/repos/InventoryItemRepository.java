package com.example.fridgesystem.repos;

import com.example.fridgesystem.models.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findByExpiresAt(LocalDate date);
    List<InventoryItem> findByUser_IdOrderByCreatedAtDesc(Long userId);
    Optional<InventoryItem> findByIdAndUser_Id(Long id, Long userId);
}

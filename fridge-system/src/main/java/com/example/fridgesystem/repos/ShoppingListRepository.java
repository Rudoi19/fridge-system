package com.example.fridgesystem.repos;

import com.example.fridgesystem.models.ShoppingList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    List<ShoppingList> findByUser_IdOrderByIdDesc(Long userId);
    Optional<ShoppingList> findByIdAndUser_Id(Long id, Long userId);
    List<ShoppingList> findByScheduledAtLessThanEqualAndMessageSentAtIsNull(LocalDateTime now);
}

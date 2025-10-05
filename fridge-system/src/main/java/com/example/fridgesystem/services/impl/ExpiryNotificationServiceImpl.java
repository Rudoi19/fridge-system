package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.ExpiryDigest;
import com.example.fridgesystem.models.InventoryItem;
import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.repos.ExpiryDigestRepository;
import com.example.fridgesystem.repos.InventoryItemRepository;
import com.example.fridgesystem.services.ExpiryNotificationService;
import com.example.fridgesystem.services.SmsSender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpiryNotificationServiceImpl implements ExpiryNotificationService {

    private final InventoryItemRepository items;
    private final ExpiryDigestRepository digests;
    private final SmsSender smsSender;

    @Override
    @Transactional
    public void sendExpiringDigestForDate(java.time.LocalDate targetDate) {
        List<InventoryItem> expiring = items.findByExpiresAt(targetDate);
        if (expiring.isEmpty()) return;

        Map<Users, List<InventoryItem>> byUser = expiring.stream()
                .collect(Collectors.groupingBy(InventoryItem::getUser));

        for (Map.Entry<Users, List<InventoryItem>> entry : byUser.entrySet()) {
            Users user = entry.getKey();
            if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) continue;

            if (digests.existsByUser_IdAndForDate(user.getId(), targetDate)) continue;

            String message = buildMessage(entry.getValue(), targetDate);
            ExpiryDigest.Status status;
            try {
                smsSender.send(user.getPhoneNumber(), message);
                status = ExpiryDigest.Status.SENT;
            } catch (Exception e) {
                status = ExpiryDigest.Status.FAILED;
            }

            digests.save(ExpiryDigest.builder()
                    .user(user)
                    .forDate(targetDate)
                    .message(message.length() > 500 ? message.substring(0, 500) : message)
                    .status(status)
                    .sentAt(LocalDateTime.now())
                    .build());
        }
    }

    private String buildMessage(List<InventoryItem> items, java.time.LocalDate date) {
        List<String> names = items.stream()
                .map(InventoryItem::getProductName)
                .sorted(String::compareToIgnoreCase)
                .toList();

        int limit = 6;
        String head = String.join(", ", names.stream().limit(limit).toList());
        int more = Math.max(0, names.size() - limit);

        String base = "Нагадування: через 2 дні (до " + date + ") спливають: " + head;
        if (more > 0) base += " +" + more + " ще";
        return base;
    }
}
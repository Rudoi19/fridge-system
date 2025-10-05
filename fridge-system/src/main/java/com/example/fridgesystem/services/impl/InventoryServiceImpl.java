// src/main/java/com/example/fridgesystem/services/impl/InventoryServiceImpl.java
package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.InventoryItem;
import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.InventoryItemDto;
import com.example.fridgesystem.models.dto.InventoryUpsertRequest;
import com.example.fridgesystem.repos.InventoryItemRepository;
import com.example.fridgesystem.repos.UserRepository;
import com.example.fridgesystem.services.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryItemRepository items;
    private final UserRepository users;

    public InventoryServiceImpl(InventoryItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryItemDto> listMy(Long userId) {
        return items.findByUser_IdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryItemDto getMy(Long userId, Long itemId) {
        InventoryItem entity = items.findByIdAndUser_Id(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item_not_found"));
        return toDto(entity);
    }

    @Override
    public InventoryItemDto createMy(Long userId, InventoryUpsertRequest req) {
        Users owner = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        InventoryItem entity = InventoryItem.builder()
                .user(owner)
                .productName(req.productName().trim())
                .expiresAt(req.expiresAt())   // може бути null
                .build();

        return toDto(items.save(entity));
    }

    @Override
    public InventoryItemDto putMy(Long userId, Long itemId, InventoryUpsertRequest req) {
        InventoryItem entity = items.findByIdAndUser_Id(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item_not_found"));

        entity.setProductName(req.productName().trim());
        entity.setExpiresAt(req.expiresAt());

        return toDto(items.save(entity));
    }

    @Override
    public InventoryItemDto patchMy(Long userId, Long itemId, Map<String, Object> fields) {
        InventoryItem entity = items.findByIdAndUser_Id(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item_not_found"));

        for (var e : fields.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            switch (k) {
                case "productName", "product_name" -> entity.setProductName(v == null ? null : String.valueOf(v).trim());
                case "expiresAt", "expires_at" -> entity.setExpiresAt(asLocalDateOrNull(v));
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unknown_field: " + k);
            }
        }
        return toDto(items.save(entity));
    }

    @Override
    public void deleteMy(Long userId, Long itemId) {
        InventoryItem entity = items.findByIdAndUser_Id(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item_not_found"));
        items.delete(entity);
    }

    private InventoryItemDto toDto(InventoryItem i) {
        return new InventoryItemDto(i.getId(), i.getProductName(), i.getExpiresAt());
    }

    private LocalDate asLocalDateOrNull(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDate d) return d;
        if (v instanceof String s && !s.isBlank()) return LocalDate.parse(s.trim());
        if (v instanceof String s && s.isBlank()) return null;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_date");
    }
}
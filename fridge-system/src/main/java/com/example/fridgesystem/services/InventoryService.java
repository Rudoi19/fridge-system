package com.example.fridgesystem.services;

import com.example.fridgesystem.models.dto.InventoryItemDto;
import com.example.fridgesystem.models.dto.InventoryUpsertRequest;

import java.util.List;
import java.util.Map;

public interface InventoryService {
    List<InventoryItemDto> listMy(Long userId);
    InventoryItemDto getMy(Long userId, Long itemId);
    InventoryItemDto createMy(Long userId, InventoryUpsertRequest req);
    InventoryItemDto putMy(Long userId, Long itemId, InventoryUpsertRequest req);
    InventoryItemDto patchMy(Long userId, Long itemId, Map<String, Object> fields);
    void deleteMy(Long userId, Long itemId);
}

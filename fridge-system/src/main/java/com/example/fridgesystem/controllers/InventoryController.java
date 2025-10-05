package com.example.fridgesystem.controllers;

import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.InventoryItemDto;
import com.example.fridgesystem.models.dto.InventoryUpsertRequest;
import com.example.fridgesystem.services.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/inventory")
public class InventoryController {

    private final InventoryService inventory;

    @GetMapping
    public ResponseEntity<List<InventoryItemDto>> list(@AuthenticationPrincipal Users user) {
        return ResponseEntity.ok(inventory.listMy(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryItemDto> get(@AuthenticationPrincipal Users user,
                                                @PathVariable Long id) {
        return ResponseEntity.ok(inventory.getMy(user.getId(), id));
    }

    @PostMapping
    public ResponseEntity<InventoryItemDto> create(@AuthenticationPrincipal Users user,
                                                   @RequestBody @Valid InventoryUpsertRequest req) {
        return ResponseEntity.status(201).body(inventory.createMy(user.getId(), req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryItemDto> put(@AuthenticationPrincipal Users user,
                                                @PathVariable Long id,
                                                @RequestBody @Valid InventoryUpsertRequest req) {
        return ResponseEntity.ok(inventory.putMy(user.getId(), id, req));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<InventoryItemDto> patch(@AuthenticationPrincipal Users user,
                                                  @PathVariable Long id,
                                                  @RequestBody Map<String, Object> fields) {
        return ResponseEntity.ok(inventory.patchMy(user.getId(), id, fields));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Users user,
                                       @PathVariable Long id) {
        inventory.deleteMy(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
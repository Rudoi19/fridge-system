package com.example.fridgesystem.controllers;

import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.*;
import com.example.fridgesystem.services.ShoppingListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/shopping-lists")
public class ShoppingListController {

    private final ShoppingListService service;

    @GetMapping
    public ResponseEntity<List<ShoppingListDto>> list(@AuthenticationPrincipal Users me) {
        return ResponseEntity.ok(service.listMy(me.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShoppingListDto> get(@AuthenticationPrincipal Users me, @PathVariable Long id) {
        return ResponseEntity.ok(service.getMy(me.getId(), id));
    }

    @PostMapping
    public ResponseEntity<ShoppingListDto> create(@AuthenticationPrincipal Users me,
                                                  @RequestBody @Valid ShoppingListCreateRequest req) {
        return ResponseEntity.status(201).body(service.createMy(me.getId(), req));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ShoppingListDto> patch(@AuthenticationPrincipal Users me,
                                                 @PathVariable Long id,
                                                 @RequestBody @Valid ShoppingListPatchRequest req) {
        return ResponseEntity.ok(service.patchMy(me.getId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Users me, @PathVariable Long id) {
        service.deleteMy(me.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/send-now")
    public ResponseEntity<Void> sendNow(@AuthenticationPrincipal Users me, @PathVariable Long id) {
        service.sendNow(me.getId(), id);
        return ResponseEntity.accepted().build();
    }
}

package com.example.fridgesystem.controllers;

import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.ProfileDto;
import com.example.fridgesystem.models.dto.ProfileUpsertRequest;
import com.example.fridgesystem.services.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/profile")
public class ProfileController {

    private final UserProfileService profiles;

    @GetMapping
    public ResponseEntity<ProfileDto> get(@AuthenticationPrincipal Users user) {
        ProfileDto dto = profiles.getMyProfile(user.getId());
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<ProfileDto> post(@AuthenticationPrincipal Users user,
                                          @RequestBody @Valid ProfileUpsertRequest req) {
        ProfileDto dto = profiles.upsertMyProfile(user.getId(), req);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping
    public ResponseEntity<ProfileDto> patch(@AuthenticationPrincipal Users user,
                                            @RequestBody Map<String, Object> fields) {
        ProfileDto dto = profiles.patchMyProfile(user.getId(), fields);
        return ResponseEntity.ok(dto);
    }
}
package com.example.fridgesystem.services;

import com.example.fridgesystem.models.dto.ProfileDto;
import com.example.fridgesystem.models.dto.ProfileUpsertRequest;

import java.util.Map;

public interface UserProfileService {

    ProfileDto getMyProfile(Long userId);
    ProfileDto upsertMyProfile(Long userId, ProfileUpsertRequest req);
    ProfileDto patchMyProfile(Long userId, Map<String, Object> fields);
}

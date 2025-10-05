package com.example.fridgesystem.models.dto;

import com.example.fridgesystem.models.enums.Goal;
import com.example.fridgesystem.models.enums.Sex;

public record ProfileDto(
        Long userId,
        String firstName,
        String lastName,
        Integer birthYear,
        Double height,
        Double weight,
        Goal goal,
        Sex sex
) {}

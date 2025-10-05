package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.dto.ProfileDto;
import com.example.fridgesystem.models.dto.ProfileUpsertRequest;
import com.example.fridgesystem.models.UserProfile;
import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.enums.Goal;
import com.example.fridgesystem.models.enums.Sex;
import com.example.fridgesystem.repos.UserProfileRepository;
import com.example.fridgesystem.repos.UserRepository;
import com.example.fridgesystem.services.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;

    public UserProfileServiceImpl(UserRepository userRepository, UserProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileDto getMyProfile(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        Optional<UserProfile> maybe = profileRepository.findById(userId);
        return maybe.map(this::toDto).orElseGet(() -> new ProfileDto(
                user.getId(), null, null, null, null, null, null, null
        ));
    }

    @Override
    @Transactional
    public ProfileDto upsertMyProfile(Long userId, ProfileUpsertRequest req) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        UserProfile profile = profileRepository.findById(userId)
                .orElseGet(() -> {
                    UserProfile p = new UserProfile();
                    p.setUser(user);
                    return p;
                });

        profile.setFirstName(req.firstName());
        profile.setLastName(req.lastName());
        profile.setBirthYear(req.birthYear());
        profile.setHeight(req.height());
        profile.setWeight(req.weight());
        profile.setGoal(req.goal());
        profile.setSex(req.sex());

        UserProfile saved = profileRepository.save(profile);
        return toDto(saved);
    }

    @Override
    @Transactional
    public ProfileDto patchMyProfile(Long userId, Map<String, Object> fields) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        UserProfile profile = profileRepository.findById(userId)
                .orElseGet(() -> {
                    UserProfile p = new UserProfile();
                    p.setUser(user);
                    return p;
                });

        for (Map.Entry<String, Object> e : fields.entrySet()) {
            String key = e.getKey();
            Object val = e.getValue();

            switch (normalizeKey(key)) {
                case "firstName" -> profile.setFirstName(asStringOrNull(val));
                case "lastName"  -> profile.setLastName(asStringOrNull(val));
                case "birthYear" -> profile.setBirthYear(asIntegerOrNull(val));
                case "height"    -> profile.setHeight(asDoubleOrNull(val));
                case "weight"    -> profile.setWeight(asDoubleOrNull(val));
                case "goal"      -> profile.setGoal(asEnumOrNull(val, Goal.class));
                case "sex"       -> profile.setSex(asEnumOrNull(val, Sex.class));
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unknown_field: " + key);
            }
        }

        UserProfile saved = profileRepository.save(profile);
        return toDto(saved);
    }

    private String normalizeKey(String key) {
        if (key == null) return "";
        return switch (key) {
            case "first_name" -> "firstName";
            case "last_name"  -> "lastName";
            case "birth_year" -> "birthYear";
            default -> key;
        };
    }

    private String asStringOrNull(Object v) {
        if (v == null) return null;
        return String.valueOf(v);
    }

    private Integer asIntegerOrNull(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s && !s.isBlank()) return Integer.valueOf(s);
        if (v instanceof String s && s.isBlank()) return null;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_integer");
    }

    private Double asDoubleOrNull(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s && !s.isBlank()) return Double.valueOf(s);
        if (v instanceof String s && s.isBlank()) return null;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_double");
    }

    private <E extends Enum<E>> E asEnumOrNull(Object v, Class<E> enumType) {
        if (v == null) return null;
        if (v instanceof String s) {
            String norm = s.trim().toUpperCase(Locale.ROOT);
            try {
                return Enum.valueOf(enumType, norm);
            } catch (IllegalArgumentException ex) {
                for (E e : enumType.getEnumConstants()) {
                    if (e.name().equalsIgnoreCase(s)) return e;
                }
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_enum: " + s);
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_enum_type");
    }

    private ProfileDto toDto(UserProfile p) {
        return new ProfileDto(
                p.getUserId(),
                p.getFirstName(),
                p.getLastName(),
                p.getBirthYear(),
                p.getHeight(),
                p.getWeight(),
                p.getGoal(),
                p.getSex()
        );
    }
}
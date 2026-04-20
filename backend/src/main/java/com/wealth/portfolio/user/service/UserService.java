package com.wealth.portfolio.user.service;

import com.wealth.portfolio.audit.service.ActivityService;
import com.wealth.portfolio.common.exception.ResourceNotFoundException;
import com.wealth.portfolio.user.dto.UpdateProfileRequest;
import com.wealth.portfolio.user.dto.UserProfileResponse;
import com.wealth.portfolio.user.model.AppUser;
import com.wealth.portfolio.user.repository.UserRepository;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ActivityService activityService;

    public UserService(UserRepository userRepository, ActivityService activityService) {
        this.userRepository = userRepository;
        this.activityService = activityService;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String email) {
        return UserProfileResponse.from(findByEmail(email));
    }

    @Transactional
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        AppUser user = findByEmail(email);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        AppUser saved = userRepository.save(user);
        activityService.record(saved.getId().toString(), "USER_PROFILE_UPDATED", "USER", saved.getId().toString(), Map.of());
        return UserProfileResponse.from(saved);
    }

    private AppUser findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.dto.request.UpdateMeRequest;
import com.medcare.doctor_platform.dto.response.UserMeResponse;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.mapper.UserSummaryMapper;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ProfileIdResolver profileIdResolver;
    private final UserSummaryMapper userSummaryMapper;

    @Transactional(readOnly = true)
    public UserMeResponse getMe(Long userId) {
        User user = loadUser(userId);
        return userSummaryMapper.toMeResponse(user, profileIdResolver.resolve(user));
    }

    @Transactional
    public UserMeResponse updateMe(Long userId, UpdateMeRequest request) {
        User user = loadUser(userId);
        if (request.visitNotifications() != null) {
            user.setVisitNotifications(request.visitNotifications());
        }
        if (request.marketingNotifications() != null) {
            user.setMarketingNotifications(request.marketingNotifications());
        }
        if (request.locationSharingAllowed() != null) {
            user.setLocationSharingAllowed(request.locationSharingAllowed());
        }
        User saved = userRepository.save(user);
        return userSummaryMapper.toMeResponse(saved, profileIdResolver.resolve(saved));
    }

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                        "Authentication is required."));
    }
}

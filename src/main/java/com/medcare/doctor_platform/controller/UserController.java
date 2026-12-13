package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.request.UpdateMeRequest;
import com.medcare.doctor_platform.dto.response.UserMeResponse;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserMeResponse getMe(@AuthenticationPrincipal User user) {
        return userService.getMe(user.getId());
    }

    @PutMapping("/me")
    public UserMeResponse updateMe(@AuthenticationPrincipal User user, @RequestBody UpdateMeRequest request) {
        return userService.updateMe(user.getId(), request);
    }
}

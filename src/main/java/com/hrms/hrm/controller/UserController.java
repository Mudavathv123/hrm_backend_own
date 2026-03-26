package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.dto.AdminPasswordChangeDto;
import com.hrms.hrm.dto.ChangePasswordRequestDto;
import com.hrms.hrm.dto.UpdateProfileRequestDto;
import com.hrms.hrm.dto.UpdateProfileResponseDto;
import com.hrms.hrm.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    @PostMapping("/save-fcm-token")
    public ResponseEntity<?> saveFcmToken(@RequestBody Map<String, String> body) {

        String token = body.get("token");
        userService.saveFcmToken(token);

        return ResponseEntity.ok("Token saved");
    }

    @PutMapping("/update-profile")
    public ResponseEntity<ApiResponse<UpdateProfileResponseDto>> updateProfile(
            @RequestBody UpdateProfileRequestDto request) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(request), "profile updated"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<?>> changePassword(@RequestBody ChangePasswordRequestDto request) {
        userService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password updated successfully"));

    }

    @PutMapping("/admin/change-password")
    public ResponseEntity<ApiResponse<?>> changeAdminPassword(
            @RequestBody AdminPasswordChangeDto request) {

        userService.changeAdminPassword(request);

        return ResponseEntity.ok(
                ApiResponse.success(null, "Admin password updated successfully"));
    }



}

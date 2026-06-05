package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.dto.AdminPasswordChangeDto;
import com.hrms.hrm.dto.ChangePasswordRequestDto;
import com.hrms.hrm.dto.UpdateProfileRequestDto;
import com.hrms.hrm.dto.UpdateProfileResponseDto;
import com.hrms.hrm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;


    @PostMapping("/save-fcm-token")
    public ResponseEntity<ApiResponse<?>> saveFcmToken(@RequestBody com.hrms.hrm.dto.FcmTokenRequestDto request) {
        userService.saveFcmToken(request.getToken());
        return ResponseEntity.ok(ApiResponse.success(null, "Token saved successfully"));
    }

    @DeleteMapping("/remove-fcm-token")
    public ResponseEntity<ApiResponse<?>> removeFcmToken() {
        userService.removeFcmToken();
        return ResponseEntity.ok(ApiResponse.success(null, "FCM token removed successfully"));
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

package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    // ─── ONBOARDING ───────────────────────────────────────────────────────────

    @GetMapping("/onboarding/checklist")
    public ResponseEntity<ApiResponse<String>> generateChecklist(
            @RequestParam String role,
            @RequestParam(defaultValue = "New Employee") String candidateName) {
        String result = aiService.generateOnboardingChecklist(role, candidateName);
        return ResponseEntity.ok(ApiResponse.success(result, "Checklist generated"));
    }

    @GetMapping("/onboarding/welcome-email")
    public ResponseEntity<ApiResponse<String>> generateWelcomeEmail(
            @RequestParam String candidateName,
            @RequestParam String role) {
        String result = aiService.generateWelcomeEmail(candidateName, role);
        return ResponseEntity.ok(ApiResponse.success(result, "Welcome email generated"));
    }

    // ─── OFFBOARDING ─────────────────────────────────────────────────────────

    @PostMapping("/offboarding/analyze")
    public ResponseEntity<ApiResponse<String>> analyzeExitFeedback(@RequestBody Map<String, String> body) {
        String employeeName = body.getOrDefault("employeeName", "Employee");
        String feedback = body.getOrDefault("feedback", "");
        String result = aiService.analyzeExitFeedback(employeeName, feedback);
        return ResponseEntity.ok(ApiResponse.success(result, "Exit feedback analyzed"));
    }

    @PostMapping("/offboarding/exit-summary")
    public ResponseEntity<ApiResponse<String>> generateExitSummary(@RequestBody Map<String, String> body) {
        String employeeName = body.getOrDefault("employeeName", "Employee");
        String role = body.getOrDefault("role", "Staff");
        String feedback = body.getOrDefault("feedback", "");
        String result = aiService.generateExitSummary(employeeName, role, feedback);
        return ResponseEntity.ok(ApiResponse.success(result, "Exit summary generated"));
    }

    // ─── CHATBOT ─────────────────────────────────────────────────────────────

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chat(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        String result = aiService.hrChat(message);
        return ResponseEntity.ok(ApiResponse.success(result, "Response generated"));
    }
}

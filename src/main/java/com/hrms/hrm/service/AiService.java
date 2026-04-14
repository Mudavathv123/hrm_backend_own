package com.hrms.hrm.service;

import com.hrms.hrm.model.AiLog;
import com.hrms.hrm.repository.AiLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${ollama.url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${ollama.model:llama3}")
    private String ollamaModel;

    private final AiLogRepository aiLogRepository;
    private final RestTemplate restTemplate;

    /**
     * Core method: sends a prompt to local Ollama and returns the text response.
     */
    public String generateResponse(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", ollamaModel);
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    ollamaUrl + "/api/generate",
                    requestBody,
                    Map.class
            );

            if (response == null) return "⚠️ No response from AI.";
            return String.valueOf(response.getOrDefault("response", "No response"));

        } catch (Exception e) {
            return "⚠️ AI service unavailable: " + e.getMessage();
        }
    }

    // ─── ONBOARDING ───────────────────────────────────────────────────────────

    public String generateOnboardingChecklist(String role, String candidateName) {
        String prompt = String.format(
                "You are an HR onboarding specialist. Generate a concise onboarding checklist for a new %s named %s joining a software company. " +
                "Format as a numbered list. Include: setup items, team introductions, tools access, training, and first-week goals. Keep it practical and under 15 items.",
                role, candidateName
        );
        String result = generateResponse(prompt);
        saveLog("ONBOARDING_CHECKLIST", "Role: " + role + ", Candidate: " + candidateName, result);
        return result;
    }

    public String generateWelcomeEmail(String candidateName, String role) {
        String prompt = String.format(
                "Write a warm, professional welcome email for %s who is joining as %s at Raynx Systems. " +
                "Include: warm greeting, start date mention, first day instructions, and excitement. Keep it under 200 words.",
                candidateName, role
        );
        String result = generateResponse(prompt);
        saveLog("WELCOME_EMAIL", "Candidate: " + candidateName + ", Role: " + role, result);
        return result;
    }

    // ─── OFFBOARDING ─────────────────────────────────────────────────────────

    public String analyzeExitFeedback(String employeeName, String feedback) {
        String prompt = String.format(
                "You are an HR analyst. Analyze this employee exit feedback from %s and provide:\n" +
                "1. Overall Sentiment (Positive/Negative/Neutral)\n" +
                "2. Key Reasons for Leaving (bullet points)\n" +
                "3. Risk Level (Low/Medium/High) for the company\n" +
                "4. Actionable Recommendations for HR\n\n" +
                "Feedback: %s",
                employeeName, feedback
        );
        String result = generateResponse(prompt);
        saveLog("EXIT_ANALYSIS", "Employee: " + employeeName + "\nFeedback: " + feedback, result);
        return result;
    }

    public String generateExitSummary(String employeeName, String role, String feedback) {
        String prompt = String.format(
                "Generate a formal exit summary for %s (Role: %s) based on feedback: \"%s\". " +
                "Include: key contributions, exit reason, knowledge transfer status, and final remarks.",
                employeeName, role, feedback
        );
        String result = generateResponse(prompt);
        saveLog("EXIT_SUMMARY", "Employee: " + employeeName, result);
        return result;
    }

    // ─── CHATBOT ─────────────────────────────────────────────────────────────

    public String hrChat(String userMessage) {
        String fullPrompt =
                "You are an HR assistant chatbot for Raynx Systems. " +
                "Help employees with questions about: leave policy, attendance, salary, holidays, appraisals, onboarding, offboarding, and HR processes. " +
                "Be concise, professional, and friendly. If you don't know a specific policy, suggest contacting HR directly.\n\n" +
                "Employee question: " + userMessage;
        String result = generateResponse(fullPrompt);
        saveLog("CHATBOT", userMessage, result);
        return result;
    }

    // ─── UTILITY ─────────────────────────────────────────────────────────────

    private void saveLog(String type, String input, String output) {
        try {
            aiLogRepository.save(AiLog.builder()
                    .type(type)
                    .input(input)
                    .output(output)
                    .build());
        } catch (Exception e) {
            System.err.println("Failed to save AI log: " + e.getMessage());
        }
    }
}

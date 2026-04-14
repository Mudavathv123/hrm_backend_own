package com.hrms.hrm.service;

import com.hrms.hrm.model.AiLog;
import com.hrms.hrm.repository.AiLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${openai.api.key:YOUR_API_KEY_HERE}")
    private String apiKey;

    private final AiLogRepository aiLogRepository;

    private final WebClient webClient = WebClient.create("https://api.openai.com/v1");

    /**
     * Core method: sends a prompt to GPT-4o-mini and returns the text response.
     */
    public String generateResponse(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", "gpt-4o-mini",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "max_tokens", 800,
                    "temperature", 0.7
            );

            Map<?, ?> response = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) return "⚠️ No response from AI.";

            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            return "⚠️ AI service unavailable: " + e.getMessage();
        }
    }

    // ─── ONBOARDING ───────────────────────────────────────────────────────────

    public String generateOnboardingChecklist(String role, String candidateName) {
        String prompt = String.format(
                "You are an HR onboarding specialist. Generate a concise onboarding checklist for a new %s named %s joining a software company. " +
                "Format as a numbered list. Include: setup items, team introductions, tools access, training, and first-week goals. Keep it practical.",
                role, candidateName
        );
        String result = generateResponse(prompt);
        saveLog("ONBOARDING_CHECKLIST", "Role: " + role + ", Candidate: " + candidateName, result);
        return result;
    }

    public String generateWelcomeEmail(String candidateName, String role) {
        String prompt = String.format(
                "Write a warm, professional welcome email for %s who is joining as %s at Raynx Systems. " +
                "Include: warm greeting, start date mention, first day instructions, and excitement about joining the team. Keep it under 200 words.",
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
                "Generate a formal exit summary report for %s (Role: %s) at Raynx Systems based on feedback: \"%s\". " +
                "Include: tenure summary, key contributions, exit reason, knowledge transfer status, and final remarks.",
                employeeName, role, feedback
        );
        String result = generateResponse(prompt);
        saveLog("EXIT_SUMMARY", "Employee: " + employeeName, result);
        return result;
    }

    // ─── CHATBOT ─────────────────────────────────────────────────────────────

    public String hrChat(String userMessage) {
        String systemContext =
                "You are an HR assistant chatbot for Raynx Systems HRMS. " +
                "You help employees with questions about: leave policy, attendance, salary, holidays, appraisals, onboarding, offboarding, and general HR processes. " +
                "Be concise, professional, and friendly. If you don't know a specific internal policy, say so and suggest contacting HR directly.";

        String fullPrompt = systemContext + "\n\nEmployee question: " + userMessage;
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
            // Don't fail the main request if logging fails
            System.err.println("Failed to save AI log: " + e.getMessage());
        }
    }
}

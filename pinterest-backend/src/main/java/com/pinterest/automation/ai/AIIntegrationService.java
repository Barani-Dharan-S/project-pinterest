package com.pinterest.automation.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinterest.automation.dto.AIContentGenerationRequest;
import com.pinterest.automation.entity.AIUsageLog;
import com.pinterest.automation.entity.AIUsageLog.RequestType;
import com.pinterest.automation.entity.AIUsageLog.UsageStatus;
import com.pinterest.automation.repository.AIUsageLogRepository;
import com.pinterest.automation.repository.UserRepository;
import com.pinterest.automation.service.PromptEngineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class AIIntegrationService {

    @Value("${openai.api-key}")
    private String openaiApiKey;

    @Value("${openai.model:gpt-4-turbo}")
    private String model;

    private final RestTemplate restTemplate;
    private final AIUsageLogRepository aiUsageLogRepository;
    private final UserRepository userRepository;
    private final PromptEngineService promptEngineService;
    private final ObjectMapper objectMapper;

    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    public AIIntegrationService(RestTemplate restTemplate, AIUsageLogRepository aiUsageLogRepository,
                               UserRepository userRepository, PromptEngineService promptEngineService) {
        this.restTemplate = restTemplate;
        this.aiUsageLogRepository = aiUsageLogRepository;
        this.userRepository = userRepository;
        this.promptEngineService = promptEngineService;
        this.objectMapper = new ObjectMapper();
    }

    public String generateTitle(UUID userId, AIContentGenerationRequest request) {
        String prompt = promptEngineService.getPromptTemplate(userId, 
                com.pinterest.automation.entity.PromptTemplate.PromptType.TITLE_GENERATION);
        String finalPrompt = promptEngineService.replacePromptPlaceholders(prompt,
                request.getNiche(), request.getTopic(), request.getStyle(), request.getTargetAudience());
        
        return callOpenAI(userId, RequestType.TITLE_GENERATION, finalPrompt);
    }

    public String generateDescription(UUID userId, AIContentGenerationRequest request, String title) {
        String prompt = promptEngineService.getPromptTemplate(userId,
                com.pinterest.automation.entity.PromptTemplate.PromptType.DESCRIPTION_GENERATION);
        String finalPrompt = String.format("%s\nTitle: %s\n\n%s",
                promptEngineService.replacePromptPlaceholders(prompt,
                        request.getNiche(), request.getTopic(), request.getStyle(), request.getTargetAudience()),
                title,
                "Generate a compelling SEO-optimized description for a Pinterest pin.");
        
        return callOpenAI(userId, RequestType.DESCRIPTION_GENERATION, finalPrompt);
    }

    public String generateHashtags(UUID userId, AIContentGenerationRequest request) {
        String prompt = promptEngineService.getPromptTemplate(userId,
                com.pinterest.automation.entity.PromptTemplate.PromptType.HASHTAG_GENERATION);
        String finalPrompt = promptEngineService.replacePromptPlaceholders(prompt,
                request.getNiche(), request.getTopic(), request.getStyle(), request.getTargetAudience());
        
        return callOpenAI(userId, RequestType.HASHTAG_GENERATION, finalPrompt);
    }

    public String generateImagePrompt(UUID userId, AIContentGenerationRequest request) {
        String prompt = promptEngineService.getPromptTemplate(userId,
                com.pinterest.automation.entity.PromptTemplate.PromptType.IMAGE_PROMPT_GENERATION);
        String finalPrompt = promptEngineService.replacePromptPlaceholders(prompt,
                request.getNiche(), request.getTopic(), request.getStyle(), request.getTargetAudience());
        
        return callOpenAI(userId, RequestType.IMAGE_PROMPT_GENERATION, finalPrompt);
    }

    public String generateSEOKeywords(UUID userId, AIContentGenerationRequest request) {
        String prompt = promptEngineService.getPromptTemplate(userId,
                com.pinterest.automation.entity.PromptTemplate.PromptType.SEO_KEYWORD_GENERATION);
        String finalPrompt = promptEngineService.replacePromptPlaceholders(prompt,
                request.getNiche(), request.getTopic(), request.getStyle(), request.getTargetAudience());
        
        return callOpenAI(userId, RequestType.SEO_KEYWORD_GENERATION, finalPrompt);
    }

    public Double scoreVirality(UUID userId, String title, String description, String hashtags) {
        String prompt = promptEngineService.getPromptTemplate(userId,
                com.pinterest.automation.entity.PromptTemplate.PromptType.VIRALITY_SCORING);
        String finalPrompt = String.format("%s\n\nTitle: %s\nDescription: %s\nHashtags: %s\n\nProvide a score from 0 to 100.",
                prompt, title, description, hashtags);
        
        String response = callOpenAI(userId, AIUsageLog.RequestType.VIRALITY_SCORING, finalPrompt);
        
        try {
            return Double.parseDouble(response.replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            log.warn("Failed to parse virality score: {}", response);
            return 50.0;
        }
    }

    private String callOpenAI(UUID userId, RequestType requestType, String userPrompt) {
        long startTime = System.currentTimeMillis();
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openaiApiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", userPrompt)
            ));
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 500);

            HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            String response = restTemplate.postForObject(OPENAI_API_URL, request, String.class);
            JsonNode responseNode = objectMapper.readTree(response);

            String content = responseNode.path("choices").get(0).path("message").path("content").asText();
            int promptTokens = responseNode.path("usage").path("prompt_tokens").asInt();
            int completionTokens = responseNode.path("usage").path("completion_tokens").asInt();
            int totalTokens = promptTokens + completionTokens;

            double cost = calculateAPIcost(totalTokens, model);
            logAIUsage(userId, requestType, promptTokens, completionTokens, totalTokens, cost, 
                      System.currentTimeMillis() - startTime, UsageStatus.SUCCESS, null);

            return content;
        } catch (Exception e) {
            log.error("OpenAI API call failed for request type: {}", requestType, e);
            logAIUsage(userId, requestType, 0, 0, 0, 0.0,
                      System.currentTimeMillis() - startTime, UsageStatus.FAILED, e.getMessage());
            throw new RuntimeException("AI content generation failed: " + e.getMessage());
        }
    }

    private double calculateAPIcost(int totalTokens, String modelName) {
        // Approximate costs (GPT-4 pricing)
        double costPer1kTokens = 0.03;
        if (modelName.contains("gpt-3.5")) {
            costPer1kTokens = 0.0015;
        }
        return (totalTokens / 1000.0) * costPer1kTokens;
    }

    private void logAIUsage(UUID userId, RequestType requestType, int promptTokens, int completionTokens,
                           int totalTokens, double cost, long responseTimeMs, UsageStatus status, String errorMessage) {
        var user = userRepository.findById(userId);
        if (user.isPresent()) {
            AIUsageLog usageLog = AIUsageLog.builder()
                    .user(user.get())
                    .requestType(requestType)
                    .model(model)
                    .promptTokens(promptTokens)
                    .completionTokens(completionTokens)
                    .totalTokens(totalTokens)
                    .cost(cost)
                    .status(status)
                    .errorMessage(errorMessage)
                    .responseTimeMs(responseTimeMs)
                    .build();

            aiUsageLogRepository.save(usageLog);
            log.info("AI usage logged - Type: {}, Tokens: {}, Cost: ${}", requestType, totalTokens, cost);
        }
    }
}

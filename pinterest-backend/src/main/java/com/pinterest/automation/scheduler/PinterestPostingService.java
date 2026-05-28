package com.pinterest.automation.scheduler;

import com.pinterest.automation.entity.ScheduledPost;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class PinterestPostingService {

    @Value("${pinterest.api-url:https://api.pinterest.com/v5}")
    private String pinterestApiUrl;

    private final RestTemplate restTemplate;

    public PinterestPostingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void publishPost(ScheduledPost scheduledPost) throws Exception {
        if (scheduledPost.getPinterestAccount() == null) {
            throw new Exception("Pinterest account not configured");
        }

        String accessToken = scheduledPost.getPinterestAccount().getAccessToken();
        String boardId = scheduledPost.getPinterestAccount().getBoardId();

        Map<String, Object> requestBody = buildPinterestRequest(scheduledPost, boardId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            String url = pinterestApiUrl + "/pins";
            Map response = restTemplate.postForObject(url, request, Map.class);
            
            if (response != null && response.containsKey("id")) {
                scheduledPost.setPinterestPinId((String) response.get("id"));
                log.info("Pin posted successfully to Pinterest - Pin ID: {}", response.get("id"));
            } else {
                throw new Exception("Failed to get Pin ID from Pinterest response");
            }
        } catch (Exception e) {
            log.error("Error posting to Pinterest API: {}", e.getMessage());
            throw e;
        }
    }

    private Map<String, Object> buildPinterestRequest(ScheduledPost scheduledPost, String boardId) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("board_id", boardId);
        requestBody.put("title", scheduledPost.getContent().getTitle());
        requestBody.put("description", scheduledPost.getContent().getDescription());
        
        if (scheduledPost.getContent().getImageUrl() != null) {
            requestBody.put("image_url", scheduledPost.getContent().getImageUrl());
        }
        
        requestBody.put("link", "https://pinterest.com");
        
        return requestBody;
    }
}

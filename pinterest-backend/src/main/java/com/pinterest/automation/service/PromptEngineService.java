package com.pinterest.automation.service;

import com.pinterest.automation.entity.PromptTemplate;
import com.pinterest.automation.entity.PromptTemplate.PromptType;
import com.pinterest.automation.exception.ResourceNotFoundException;
import com.pinterest.automation.repository.PromptTemplateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class PromptEngineService {

    private final PromptTemplateRepository promptTemplateRepository;

    public PromptEngineService(PromptTemplateRepository promptTemplateRepository) {
        this.promptTemplateRepository = promptTemplateRepository;
    }

    public String getPromptTemplate(UUID userId, PromptType promptType) {
        List<PromptTemplate> userPrompts = promptTemplateRepository
                .findByUserIdAndPromptTypeAndIsActive(userId, promptType, true);
        
        if (!userPrompts.isEmpty()) {
            return userPrompts.get(0).getTemplate();
        }

        List<PromptTemplate> globalPrompts = promptTemplateRepository
                .findByPromptTypeAndIsGlobalAndIsActive(promptType, true, true);
        
        if (!globalPrompts.isEmpty()) {
            return globalPrompts.get(0).getTemplate();
        }

        throw new ResourceNotFoundException("No prompt template found for type: " + promptType);
    }

    public String replacePromptPlaceholders(String template, String niche, String topic, 
                                           String style, String targetAudience) {
        return template
                .replace("{{niche}}", niche != null ? niche : "")
                .replace("{{topic}}", topic != null ? topic : "")
                .replace("{{style}}", style != null ? style : "")
                .replace("{{targetAudience}}", targetAudience != null ? targetAudience : "");
    }

    public PromptTemplate saveCustomPrompt(UUID userId, PromptType promptType, 
                                          String name, String template, String description) {
        PromptTemplate prompt = PromptTemplate.builder()
                .user(new com.pinterest.automation.entity.User() {{ setId(userId); }})
                .promptType(promptType)
                .name(name)
                .template(template)
                .description(description)
                .isGlobal(false)
                .isActive(true)
                .version(1)
                .build();

        return promptTemplateRepository.save(prompt);
    }

    public PromptTemplate createGlobalPrompt(PromptType promptType, String name, 
                                            String template, String description) {
        PromptTemplate prompt = PromptTemplate.builder()
                .promptType(promptType)
                .name(name)
                .template(template)
                .description(description)
                .isGlobal(true)
                .isActive(true)
                .version(1)
                .build();

        return promptTemplateRepository.save(prompt);
    }

    public List<PromptTemplate> getUserPrompts(UUID userId) {
        return promptTemplateRepository.findByUserIdAndIsActive(userId, true, Pageable.ofSize(Integer.MAX_VALUE)).getContent();
    }

    @Transactional
    public void deactivatePrompt(UUID promptId) {
        PromptTemplate prompt = promptTemplateRepository.findById(promptId)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt template not found"));
        prompt.setIsActive(false);
        promptTemplateRepository.save(prompt);
    }

    public PromptTemplate updatePromptTemplate(UUID promptId, String name, PromptType promptType, String template, String description) {
        PromptTemplate prompt = promptTemplateRepository.findById(promptId)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt template not found"));

        prompt.setName(name);
        prompt.setPromptType(promptType);
        prompt.setTemplate(template);
        prompt.setDescription(description);
        prompt.setVersion(prompt.getVersion() + 1);

        return promptTemplateRepository.save(prompt);
    }
}

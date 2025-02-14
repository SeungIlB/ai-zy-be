package com.elice.ai_zy.ai.controller;

import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.dto.AIRequest;
import com.elice.ai_zy.ai.service.AIChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/public")
@RestController
public class AIChatController {

//    @Value("${openai.model}")
//    private String model;
//
//    @Value("${openai.api.url}")
//    private String apiURL;

//    private RestTemplate template;
    private AIChatService aiChatService;

    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

//    @GetMapping("/ai/test")
//    public String chat(@RequestParam(name = "prompt")String prompt){
//
//        AIChatRequest request = new AIChatRequest(model, prompt);
//        ChatGPTResponse chatGPTResponse =  template.postForObject(apiURL, request, ChatGPTResponse.class);
//
//        return chatGPTResponse.getChoices().get(0).getMessage().getContent();
//    }

    @GetMapping("/ai")
    public ResponseEntity<AIChatResponse> getAIChat(@RequestBody AIRequest aiRequest){
        AIChatResponse aiChatResponse = aiChatService.getAIChat(aiRequest);
        return ResponseEntity.ok(aiChatResponse);
    }
}
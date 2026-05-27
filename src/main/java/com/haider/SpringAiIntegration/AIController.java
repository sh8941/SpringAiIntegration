package com.haider.SpringAiIntegration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AIController {
    ChatClient chatClient;
    EmbeddingModel embeddingModel;

    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public AIController(ChatClient.Builder builder,EmbeddingModel embeddingModel) {
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor
                        .builder(chatMemory)
                        .build())
                .build();
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable String message) {
         ChatResponse chatResponse = chatClient
                .prompt(message)
                .call()
                .chatResponse();

         System.out.println(chatResponse.getMetadata().toString());

         String response = chatResponse.getResult().getOutput().getText();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/recomended")
    public ResponseEntity<String> recomended(@RequestParam String type,
                                             @RequestParam String year,
                                             @RequestParam String lang) {

        String tempt = """
            I want to watch a {type} movie tonight with good rating,
            looking for movies around this year {year}.
            the language i am looking for is {lang}.
            Suggest one specific movie and tell me the cast and length of the movie.
            """;

        PromptTemplate promptTemplate = new PromptTemplate(tempt);
        Prompt prompt = promptTemplate.create(Map.of(
                "type", type,
                "year", year,
                "lang", lang
        ));

        String response = chatClient
                .prompt(prompt)
                .call()
                .content();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/embding")
    public float[] embeding(@RequestParam String text){
        return embeddingModel.embed(text);
    }
}

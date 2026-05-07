package acc.br.GenAi.controller;

import acc.br.GenAi.dto.ChatRequest;
import acc.br.GenAi.dto.ChatResponse;
import acc.br.GenAi.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return chatService.chat(request);
    }
}
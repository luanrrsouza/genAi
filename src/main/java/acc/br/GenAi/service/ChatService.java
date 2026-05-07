package acc.br.GenAi.service;

import acc.br.GenAi.dto.ChatRequest;
import acc.br.GenAi.dto.ChatResponse;
import acc.br.GenAi.entity.Chat;
import acc.br.GenAi.exception.AiServiceException;
import acc.br.GenAi.repository.ChatRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatRepository chatRepository;

    public ChatService(ChatClient.Builder builder, ChatRepository chatRepository) {
        this.chatClient = builder.build();
        this.chatRepository = chatRepository;
    }

    public ChatResponse chat(ChatRequest request) {
        String response = processPrompt(request.prompt());

        return new ChatResponse(request.prompt(), response);
    }

    public String chat(String prompt) {
        return processPrompt(prompt);
    }

    private String processPrompt(String prompt) {
        validatePrompt(prompt);

        try {
            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            chatRepository.save(new Chat(prompt, response));

            return response;

        } catch (Exception error) {
            throw new AiServiceException("Não foi possível gerar a resposta da IA no momento. Tente novamente em alguns instantes.");
        }
    }

    private void validatePrompt(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("O prompt não pode ser vazio.");
        }
    }
}
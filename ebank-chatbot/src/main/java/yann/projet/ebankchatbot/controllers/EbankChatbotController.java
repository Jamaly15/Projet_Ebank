
package yann.projet.ebankchatbot.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EbankChatbotController {

    private final ChatClient chatClient;

    public EbankChatbotController(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService) {

        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .build();
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam(name = "query", defaultValue = "Bonjour") String query,
            @RequestParam(name = "conversationId") String conversationId) {

        return chatClient.prompt()
                .user(query)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }
}

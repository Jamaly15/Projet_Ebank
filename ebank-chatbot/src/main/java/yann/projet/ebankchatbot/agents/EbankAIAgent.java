
package yann.projet.ebankchatbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class EbankAIAgent {

    private final ChatClient chatClient;

    public EbankAIAgent(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService,
            ToolCallbackProvider tools) {

        // Vérifier les outils MCP disponibles
        System.out.println("========== OUTILS MCP DISPONIBLES ==========");

        for (var tool : tools.getToolCallbacks()) {
            System.out.println(
                    tool.getToolDefinition().name()
            );
        }

        System.out.println("============================================");

        this.chatClient = chatClientBuilder
                .defaultSystem("Vous êtes un assistaant qui se charge " +
                        "de répondre aux questions de l'utilisateur à propos des clients et des comptes bancaires," +
                        " en fonction du contexte fourni." +
                        "si aucun texte n'est fourni, répond JE NE SAIS PAS")
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .defaultTools(tools)
                .build();
    }

    public String chat(String query, String sessionId) {

        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(
                        SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY,
                        sessionId
                ))
                .call()
                .content();
    }
    public String chat(Prompt prompt) {
        return chatClient.prompt(prompt).call().content();
    }
}

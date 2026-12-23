package yann.projet.ebankchatbot.controllers.telegram;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import yann.projet.ebankchatbot.agents.EbankAIAgent;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    private final EbankAIAgent aiAgent;

    public TelegramBot(EbankAIAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update telegramRequest) {
        try {
            if (!telegramRequest.hasMessage()) return;

            Long chatId = telegramRequest.getMessage().getChatId();
            String messageText = telegramRequest.getMessage().getText();

            List<PhotoSize> photos = telegramRequest.getMessage().getPhoto();
            List<Media> mediaList = new ArrayList<>();

            String caption = telegramRequest.getMessage().getCaption();

            if (photos != null && !photos.isEmpty()) {

                if (caption == null) {
                    caption = "What do you see in this image?";
                }

                PhotoSize photo = photos.get(photos.size() - 1);

                GetFile getFile = new GetFile();
                getFile.setFileId(photo.getFileId());

                org.telegram.telegrambots.meta.api.objects.File telegramFile =
                        execute(getFile);

                String fileUrl = "https://api.telegram.org/file/bot"
                        + getBotToken() + "/" + telegramFile.getFilePath();

                URL textUrl = new URL(fileUrl);

                mediaList.add(Media.builder()
                        .id(photo.getFileId())
                        .mimeType(MimeTypeUtils.IMAGE_JPEG)
                        .data(new UrlResource(textUrl))
                        .build());
            }

            String query = messageText != null ? messageText : caption;

            UserMessage userMessage = UserMessage.builder()
                    .text(query != null ? query : "")
                    .media(mediaList)
                    .build();

            sendTypingQuestion(chatId);

            String sessionId = "telegram-" + chatId;

            String answer = aiAgent.chat(query, sessionId);

            sendTextMessage(chatId, answer);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBotUsername() {
        return "GroupBot";
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    private void sendTextMessage(long chatId, String text)
            throws TelegramApiException {

        SendMessage sendMessage = new SendMessage(
                String.valueOf(chatId), text
        );

        execute(sendMessage);
    }

    private void sendTypingQuestion(long chatId)
            throws TelegramApiException {

        SendChatAction chatAction = new SendChatAction();
        chatAction.setChatId(String.valueOf(chatId));
        chatAction.setAction(ActionType.TYPING);

        execute(chatAction);
    }
}
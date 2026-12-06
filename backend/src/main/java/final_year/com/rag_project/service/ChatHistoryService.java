package final_year.com.rag_project.service;

import java.util.List;
import java.util.UUID;

import final_year.com.rag_project.dto.AnswerResponse;
import final_year.com.rag_project.dto.ChatMessage;
import final_year.com.rag_project.dto.ChatSummary;
import final_year.com.rag_project.repository.ChatHistoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatHistoryService {

    private static final String NEW_CHAT_TITLE = "New chat";

    private final ChatHistoryRepository chatHistoryRepository;

    public ChatHistoryService(ChatHistoryRepository chatHistoryRepository) {
        this.chatHistoryRepository = chatHistoryRepository;
    }

    public ChatSummary createChat(String ownerEmail) {
        return chatHistoryRepository.createChat(UUID.randomUUID(), ownerEmail, NEW_CHAT_TITLE);
    }

    public List<ChatSummary> listChats(String ownerEmail) {
        return chatHistoryRepository.listChats(ownerEmail);
    }

    public List<ChatMessage> listMessages(String ownerEmail, UUID chatId) {
        requireOwnership(ownerEmail, chatId);
        return chatHistoryRepository.listMessages(chatId);
    }

    public void requireOwnership(String ownerEmail, UUID chatId) {
        if (!chatHistoryRepository.existsByOwner(ownerEmail, chatId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found");
        }
    }

    @Transactional
    public void saveExchange(
            String ownerEmail,
            UUID chatId,
            String question,
            AnswerResponse answer) {
        requireOwnership(ownerEmail, chatId);
        chatHistoryRepository.updateTitle(ownerEmail, chatId, NEW_CHAT_TITLE, createTitle(question));
        chatHistoryRepository.insertMessage(chatId, "user", question, List.of());
        chatHistoryRepository.insertMessage(chatId, "assistant", answer.answer(), answer.sources());
    }

    private static String createTitle(String question) {
        String title = question.strip().replaceAll("\\s+", " ");
        if (title.length() > 60) {
            return title.substring(0, 57) + "...";
        }
        return title;
    }
}

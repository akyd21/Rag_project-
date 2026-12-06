package final_year.com.rag_project.controller;

import java.util.List;
import java.util.UUID;

import final_year.com.rag_project.dto.ChatMessage;
import final_year.com.rag_project.dto.ChatSummary;
import final_year.com.rag_project.service.ChatHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatHistoryService chatHistoryService;

    public ChatController(ChatHistoryService chatHistoryService) {
        this.chatHistoryService = chatHistoryService;
    }

    @GetMapping
    public List<ChatSummary> listChats(
            @AuthenticationPrincipal OAuth2User user) {
        return chatHistoryService.listChats(ownerEmail(user));
    }

    @PostMapping
    public ChatSummary createChat(
            @AuthenticationPrincipal OAuth2User user) {
        return chatHistoryService.createChat(ownerEmail(user));
    }

    @GetMapping("/{chatId}/messages")
    public List<ChatMessage> listMessages(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable UUID chatId) {
        return chatHistoryService.listMessages(ownerEmail(user), chatId);
    }

    static String ownerEmail(OAuth2User user) {
        String email = user == null ? null : user.getAttribute("email");
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "The signed-in account does not provide an email address");
        }
        return email;
    }
}

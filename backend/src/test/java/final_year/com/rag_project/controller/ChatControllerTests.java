package final_year.com.rag_project.controller;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import final_year.com.rag_project.dto.ChatMessage;
import final_year.com.rag_project.dto.ChatSummary;
import final_year.com.rag_project.service.ChatHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatControllerTests {

    private static final String OWNER_EMAIL = "owner@example.com";

    private ChatHistoryService chatHistoryService;
    private ChatController chatController;
    private OAuth2User user;

    @BeforeEach
    void setUp() {
        chatHistoryService = mock(ChatHistoryService.class);
        chatController = new ChatController(chatHistoryService);
        user = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", OWNER_EMAIL),
                "email");
    }

    @Test
    void listsOnlyTheSignedInUsersChats() {
        List<ChatSummary> chats = List.of(
                new ChatSummary(
                        UUID.randomUUID(), "Resume questions", Instant.now()));
        when(chatHistoryService.listChats(OWNER_EMAIL)).thenReturn(chats);

        assertEquals(chats, chatController.listChats(user));
        verify(chatHistoryService).listChats(OWNER_EMAIL);
    }

    @Test
    void createsChatForTheSignedInUser() {
        ChatSummary chat = new ChatSummary(
                UUID.randomUUID(), "New chat", Instant.now());
        when(chatHistoryService.createChat(OWNER_EMAIL)).thenReturn(chat);

        assertEquals(chat, chatController.createChat(user));
        verify(chatHistoryService).createChat(OWNER_EMAIL);
    }

    @Test
    void loadsMessagesForTheRequestedChat() {
        UUID chatId = UUID.randomUUID();
        List<ChatMessage> messages = List.of(
                new ChatMessage(
                        1, "user", "What skills are listed?", List.of(), Instant.now()));
        when(chatHistoryService.listMessages(OWNER_EMAIL, chatId)).thenReturn(messages);

        assertEquals(messages, chatController.listMessages(user, chatId));
        verify(chatHistoryService).listMessages(OWNER_EMAIL, chatId);
    }
}

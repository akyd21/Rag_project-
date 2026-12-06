package final_year.com.rag_project.service;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import final_year.com.rag_project.repository.ChatHistoryRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatHistoryServiceTests {

    private ChatHistoryRepository chatHistoryRepository;
    private ChatHistoryService chatHistoryService;

    @BeforeEach
    void setUp() {
        chatHistoryRepository = mock(ChatHistoryRepository.class);
        chatHistoryService = new ChatHistoryService(chatHistoryRepository);
    }

    @Test
    void rejectsChatsNotOwnedByTheSignedInAccount() {
        String ownerEmail = "owner@example.com";
        UUID chatId = UUID.randomUUID();
        when(chatHistoryRepository.existsByOwner(ownerEmail, chatId)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatHistoryService.requireOwnership(ownerEmail, chatId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(chatHistoryRepository).existsByOwner(ownerEmail, chatId);
    }
}

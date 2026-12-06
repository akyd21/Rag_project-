package final_year.com.rag_project.service;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

class PdfServiceTests {

    private VectorStore vectorStore;
    private PdfService pdfService;

    @BeforeEach
    void setUp() {
        vectorStore = mock(VectorStore.class);
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        when(builder.build()).thenReturn(mock(ChatClient.class));
        pdfService = new PdfService(vectorStore, builder, 0.3, 4);
    }

    @Test
    void askSearchesOnlyTheCurrentUsersChatDocuments() {
        String ownerEmail = "owner@example.com";
        UUID chatId = UUID.randomUUID();
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of());

        pdfService.ask("What skills are listed?", ownerEmail, chatId, List.of());

        ArgumentCaptor<SearchRequest> requestCaptor = ArgumentCaptor.forClass(SearchRequest.class);
        verify(vectorStore).similaritySearch(requestCaptor.capture());
        Filter.Expression filter = requestCaptor.getValue().getFilterExpression();
        String filterText = filter.toString();

        assertTrue(filterText.contains("ownerEmail"));
        assertTrue(filterText.contains(ownerEmail));
        assertTrue(filterText.contains("chatId"));
        assertTrue(filterText.contains(chatId.toString()));
    }
}

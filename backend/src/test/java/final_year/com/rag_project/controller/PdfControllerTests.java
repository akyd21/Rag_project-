package final_year.com.rag_project.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import final_year.com.rag_project.service.ChatHistoryService;
import final_year.com.rag_project.service.PdfService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PdfControllerTests {

    private static final String OWNER_EMAIL = "owner@example.com";

    private PdfService pdfService;
    private ChatHistoryService chatHistoryService;
    private PdfController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        pdfService = mock(PdfService.class);
        chatHistoryService = mock(ChatHistoryService.class);
        controller = new PdfController(pdfService, chatHistoryService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    void uploadReturnsHelpfulErrorWhenFileFieldIsMissing() throws Exception {
        mockMvc.perform(multipart("/api/upload"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Missing required multipart field: file"));

        verifyNoInteractions(pdfService, chatHistoryService);
    }

    @Test
    void uploadRequiresAChatId() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Missing required chatId field"));

        verifyNoInteractions(pdfService, chatHistoryService);
    }

    @Test
    void uploadRejectsFilesThatAreNotPdfs() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.txt", "text/plain", "not a PDF".getBytes());

        mockMvc.perform(multipart("/api/upload")
                        .file(file)
                        .param("chatId", UUID.randomUUID().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Sirf .pdf file upload karo"));

        verifyNoInteractions(pdfService, chatHistoryService);
    }

    @Test
    void uploadStoresPdfInTheOwnedChat() throws Exception {
        UUID chatId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", new byte[]{1, 2, 3});
        OAuth2User user = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", OWNER_EMAIL),
                "email");
        when(pdfService.upload(any(MultipartFile.class), eq(OWNER_EMAIL), eq(chatId))).thenReturn(2);

        var response = controller.upload(file, chatId, user);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("resume.pdf", response.getBody().get("file"));
        assertEquals(2, response.getBody().get("chunks"));
        verify(chatHistoryService).requireOwnership(OWNER_EMAIL, chatId);
        verify(pdfService).upload(file, OWNER_EMAIL, chatId);
    }
}

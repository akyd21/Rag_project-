package final_year.com.rag_project.controller;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import final_year.com.rag_project.dto.AnswerResponse;
import final_year.com.rag_project.dto.AskRequest;
import final_year.com.rag_project.dto.ChatMessage;
import final_year.com.rag_project.service.ChatHistoryService;
import final_year.com.rag_project.service.PdfService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class PdfController {

    private final PdfService pdfService;
    private final ChatHistoryService chatHistoryService;

    public PdfController(PdfService pdfService, ChatHistoryService chatHistoryService) {
        this.pdfService = pdfService;
        this.chatHistoryService = chatHistoryService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "chatId", required = false) UUID chatId,
            @AuthenticationPrincipal OAuth2User user)
            throws IOException {
        if (file == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing required multipart field: file"));
        }
        if (chatId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing required chatId field"));
        }

        String name = file.getOriginalFilename();
        if (file.isEmpty() || name == null || !name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sirf .pdf file upload karo"));
        }
        String ownerEmail = ChatController.ownerEmail(user);
        chatHistoryService.requireOwnership(ownerEmail, chatId);
        int chunks = pdfService.upload(file, ownerEmail, chatId);
        return ResponseEntity.ok(Map.of("file", name, "chunks", chunks, "chatId", chatId));
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(
            @RequestBody(required = false) AskRequest request,
            @AuthenticationPrincipal OAuth2User user) {
        if (request == null || request.question() == null || request.question().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sawal khali hai"));
        }
        if (request.chatId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing required chatId field"));
        }

        String ownerEmail = ChatController.ownerEmail(user);
        List<ChatMessage> history = chatHistoryService.listMessages(ownerEmail, request.chatId());
        AnswerResponse answer = pdfService.ask(
                request.question(),
                ownerEmail,
                request.chatId(),
                history);
        chatHistoryService.saveExchange(ownerEmail, request.chatId(), request.question(), answer);
        return ResponseEntity.ok(answer);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadInput(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

}
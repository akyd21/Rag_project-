package final_year.com.rag_project.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import final_year.com.rag_project.dto.AnswerResponse;
import final_year.com.rag_project.dto.ChatMessage;
@Service
public class PdfService {

    static final String NO_ANSWER =
            "Mujhe PDF mein is sawal ka jawab nahi mila. (I don't have the answer.)";

    private static final String SYSTEM_PROMPT = """
            You answer questions about the PDF excerpts provided in the current conversation.
            Use earlier conversation only to understand follow-up references; use the PDF excerpts
            as the only source of factual answers. If the excerpts do not contain the answer,
            reply with exactly NOT_FOUND. Answer briefly in the language of the latest question.
            """;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final double threshold;
    private final int topK;

    public PdfService(VectorStore vectorStore,
                      ChatClient.Builder builder,
                      @Value("${rag.similarity-threshold:0.5}") double threshold,
                      @Value("${rag.top-k:4}") int topK) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
        this.threshold = threshold;
        this.topK = topK;
    }



    // ---------- UPLOAD ----------
    public int upload(MultipartFile file, String ownerEmail, UUID chatId) throws IOException {
        String filename = file.getOriginalFilename();
        FilterExpressionBuilder filterBuilder = new FilterExpressionBuilder();
        var chatFilter = filterBuilder.and(
                filterBuilder.eq("ownerEmail", ownerEmail),
                filterBuilder.eq("chatId", chatId.toString()));

        vectorStore.delete(
                filterBuilder.and(chatFilter, filterBuilder.eq("source", filename)).build());

        // 2. PDF se text nikalo
        var resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        List<Document> pages = new TikaDocumentReader(resource).get();

        // 3. Source (file ka naam) lagao
        List<Document> docs = pages.stream()
                .filter(d -> d.getText() != null && !d.getText().isBlank())
                .map(d -> new Document(d.getText(), Map.of(
                        "source", String.valueOf(filename),
                        "ownerEmail", ownerEmail,
                        "chatId", chatId.toString())))
                .toList();

        if (docs.isEmpty()) {
            throw new IllegalArgumentException(
                    "PDF mein text nahi mila. Shayad ye scanned (image wali) PDF hai.");
        }

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .build();

            List<Document> chunks = splitter.apply(docs);

            vectorStore.add(chunks);

            return chunks.size();

            
    }

    
    // ---------- ASK ----------
    public AnswerResponse ask(
            String question,
            String ownerEmail,
            UUID chatId,
            List<ChatMessage> history) {
        FilterExpressionBuilder filterBuilder = new FilterExpressionBuilder();
        var chatFilter = filterBuilder.and(
                filterBuilder.eq("ownerEmail", ownerEmail),
                filterBuilder.eq("chatId", chatId.toString()));
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(topK)
                        .similarityThreshold(threshold)
                        .filterExpression(chatFilter.build())
                        .build());

        if (docs.isEmpty()) {
            return new AnswerResponse(NO_ANSWER, List.of());
        }

        String context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));
        String conversation = history.stream()
                .map(message -> (message.role().equals("user") ? "User: " : "Assistant: ")
                        + message.content())
                .collect(Collectors.joining("\n"));

        String answer = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(u -> u.text("""
                                PREVIOUS CONVERSATION:
                                {history}

                                PDF EXCERPTS:
                                {context}

                                CURRENT QUESTION:
                                {question}
                                """)
                        .param("history", conversation.isBlank() ? "None" : conversation)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();

        if (answer == null || answer.isBlank() || answer.contains("NOT_FOUND")) {
            return new AnswerResponse(NO_ANSWER, List.of());
        }

        List<String> sources = docs.stream()
                .map(d -> String.valueOf(d.getMetadata().get("source")))
                .distinct()
                .toList();

        return new AnswerResponse(answer.trim(), sources);
    }
}
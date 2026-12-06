package final_year.com.rag_project.dto;

import java.time.Instant;
import java.util.List;

public record ChatMessage(
        long id,
        String role,
        String content,
        List<String> sources,
        Instant createdAt) {}

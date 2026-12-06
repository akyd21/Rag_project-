package final_year.com.rag_project.dto;

import java.time.Instant;
import java.util.UUID;

public record ChatSummary(UUID id, String title, Instant updatedAt) {}

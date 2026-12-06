package final_year.com.rag_project.dto;

import java.util.UUID;

public record AskRequest(UUID chatId, String question) {}

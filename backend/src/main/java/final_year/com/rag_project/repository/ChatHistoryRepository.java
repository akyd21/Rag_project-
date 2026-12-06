package final_year.com.rag_project.repository;

import java.sql.Array;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import final_year.com.rag_project.dto.ChatMessage;
import final_year.com.rag_project.dto.ChatSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ChatHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChatHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ChatSummary createChat(UUID id, String ownerEmail, String title) {
        jdbcTemplate.update(
                "INSERT INTO chat_sessions (id, owner_email, title) VALUES (?, ?, ?)",
                id,
                ownerEmail,
                title);
        return jdbcTemplate.queryForObject(
                "SELECT id, title, updated_at FROM chat_sessions WHERE id = ?",
                CHAT_SUMMARY_ROW_MAPPER,
                id);
    }

    public List<ChatSummary> listChats(String ownerEmail) {
        return jdbcTemplate.query(
                """
                SELECT id, title, updated_at
                FROM chat_sessions
                WHERE owner_email = ?
                ORDER BY updated_at DESC
                LIMIT 100
                """,
                CHAT_SUMMARY_ROW_MAPPER,
                ownerEmail);
    }

    public List<ChatMessage> listMessages(UUID chatId) {
        return jdbcTemplate.query(
                """
                SELECT id, role, content, sources, created_at
                FROM (
                    SELECT id, role, content, sources, created_at
                    FROM chat_messages
                    WHERE chat_id = ?
                    ORDER BY id DESC
                    LIMIT 20
                ) recent_messages
                ORDER BY id
                """,
                CHAT_MESSAGE_ROW_MAPPER,
                chatId);
    }

    public boolean existsByOwner(String ownerEmail, UUID chatId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chat_sessions WHERE id = ? AND owner_email = ?",
                Integer.class,
                chatId,
                ownerEmail);
        return count != null && count > 0;
    }

    public void updateTitle(String ownerEmail, UUID chatId, String defaultTitle, String title) {
        jdbcTemplate.update(
                """
                UPDATE chat_sessions
                SET title = CASE WHEN title = ? THEN ? ELSE title END,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ? AND owner_email = ?
                """,
                defaultTitle,
                title,
                chatId,
                ownerEmail);
    }

    public void insertMessage(UUID chatId, String role, String content, List<String> sources) {
        PreparedStatementCreator creator = connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO chat_messages (chat_id, role, content, sources) VALUES (?, ?, ?, ?)");
            statement.setObject(1, chatId);
            statement.setString(2, role);
            statement.setString(3, content);
            Array sqlSources = connection.createArrayOf("text", sources.toArray(String[]::new));
            statement.setArray(4, sqlSources);
            return statement;
        };
        jdbcTemplate.update(creator);
    }

    private static final RowMapper<ChatSummary> CHAT_SUMMARY_ROW_MAPPER = (rs, rowNum) ->
            new ChatSummary(
                    UUID.fromString(rs.getString("id")),
                    rs.getString("title"),
                    toInstant(rs.getTimestamp("updated_at")));

    private static final RowMapper<ChatMessage> CHAT_MESSAGE_ROW_MAPPER = (rs, rowNum) -> {
        Array sqlSources = rs.getArray("sources");
        List<String> sources = sqlSources == null
                ? List.of()
                : Arrays.asList((String[]) sqlSources.getArray());
        return new ChatMessage(
                rs.getLong("id"),
                rs.getString("role"),
                rs.getString("content"),
                sources,
                toInstant(rs.getTimestamp("created_at")));
    };

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp.toInstant();
    }
}

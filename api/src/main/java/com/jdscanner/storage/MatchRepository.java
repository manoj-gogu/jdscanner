package com.jdscanner.storage;

import com.jdscanner.model.MatchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;

/** Persists match results to PostgreSQL, one row per unique request. */
@Repository
public class MatchRepository {

    private static final Logger log = LoggerFactory.getLogger(MatchRepository.class);
    private static final String INSERT = """
        INSERT INTO match_results (request_hash, resume_text, jd_text, score, matched_skills, missing_skills)
        VALUES (?, ?, ?, ?, ?, ?)
        ON CONFLICT (request_hash) DO NOTHING
        """;

    private final JdbcTemplate jdbc;

    public MatchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(MatchResult result, String resumeText, String jdText) {
        try {
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(INSERT);
                statement.setString(1, result.requestHash());
                statement.setString(2, resumeText);
                statement.setString(3, jdText);
                statement.setDouble(4, result.score());
                statement.setArray(5, connection.createArrayOf("text", result.matchedSkills().toArray()));
                statement.setArray(6, connection.createArrayOf("text", result.missingSkills().toArray()));
                return statement;
            });
        } catch (DataAccessException e) {
            log.warn("Saving match result failed: {}", e.getMessage());
        }
    }
}

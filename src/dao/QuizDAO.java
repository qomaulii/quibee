package dao;

import database.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import model.*;

public class QuizDAO {

    private static final int TOTAL_QUESTIONS = 10;

    public QuizSession createSession(
            long userId,
            int categoryId,
            int levelId,
            List<Question> questions) throws SQLException {

        validateSessionData(userId, categoryId, levelId, questions);

        BigDecimal maxScore = calculateMaxScore(questions);

        String attemptSQL =
                "SELECT COALESCE(MAX(attempt_number), 0) + 1 AS next_attempt " +
                "FROM quiz_sessions " +
                "WHERE user_id = ? AND category_id = ? AND level_id = ?";

        String insertSessionSQL =
                "INSERT INTO quiz_sessions " +
                "(user_id, category_id, level_id, attempt_number, " +
                "total_questions, max_score) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        String insertQuestionsSQL =
                "INSERT INTO quiz_session_questions " +
                "(session_id, question_id, display_order) " +
                "VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int attemptNumber;

                try (PreparedStatement statement =
                             connection.prepareStatement(attemptSQL)) {

                    statement.setLong(1, userId);
                    statement.setInt(2, categoryId);
                    statement.setInt(3, levelId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Gagal menentukan nomor percobaan."
                            );
                        }

                        attemptNumber = resultSet.getInt("next_attempt");
                    }
                }

                long sessionId;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertSessionSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    statement.setLong(1, userId);
                    statement.setInt(2, categoryId);
                    statement.setInt(3, levelId);
                    statement.setInt(4, attemptNumber);
                    statement.setInt(5, questions.size());
                    statement.setBigDecimal(6, maxScore);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "ID sesi tidak berhasil diperoleh."
                            );
                        }

                        sessionId = keys.getLong(1);
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(insertQuestionsSQL)) {

                    for (int i = 0; i < questions.size(); i++) {

                        statement.setLong(1, sessionId);
                        statement.setLong(
                                2,
                                questions.get(i).getQuestionId()
                        );
                        statement.setInt(3, i + 1);

                        statement.addBatch();
                    }

                    int[] results = statement.executeBatch();

                    if (results.length != TOTAL_QUESTIONS) {
                        throw new SQLException(
                                "Jumlah soal yang tercatat tidak sesuai."
                        );
                    }

                    for (int result : results) {

                        if (result == Statement.EXECUTE_FAILED) {
                            throw new SQLException(
                                    "Gagal mencatat soal ke sesi kuis."
                            );
                        }
                    }
                }

                connection.commit();

                return new QuizSession(
                        sessionId,
                        userId,
                        categoryId,
                        levelId,
                        attemptNumber,
                        "IN_PROGRESS",
                        questions.size(),
                        maxScore
                );

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    public void markQuestionPresented(
            long sessionId,
            long questionId) throws SQLException {

        if (sessionId <= 0 || questionId <= 0) {
            throw new IllegalArgumentException(
                    "ID sesi dan soal harus valid."
            );
        }

        String checkSQL =
                "SELECT 1 FROM quiz_session_questions " +
                "WHERE session_id = ? AND question_id = ?";

        String updateSQL =
                "UPDATE quiz_session_questions " +
                "SET presented_at = COALESCE(presented_at, CURRENT_TIMESTAMP) " +
                "WHERE session_id = ? AND question_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            try (PreparedStatement statement =
                         connection.prepareStatement(checkSQL)) {

                statement.setLong(1, sessionId);
                statement.setLong(2, questionId);

                try (ResultSet resultSet = statement.executeQuery()) {

                    if (!resultSet.next()) {
                        throw new SQLException(
                                "Soal tidak terdaftar pada sesi kuis ini."
                        );
                    }
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(updateSQL)) {

                statement.setLong(1, sessionId);
                statement.setLong(2, questionId);

                statement.executeUpdate();
            }
        }
    }

    public void saveAnswers(
            long sessionId,
            long questionId,
            List<QuizAnswer> answers,
            Integer timeSpentSeconds) throws SQLException {

        if (sessionId <= 0 || questionId <= 0) {
            throw new IllegalArgumentException(
                    "ID sesi dan soal harus valid."
            );
        }

        if (answers == null) {
            throw new IllegalArgumentException(
                    "Daftar jawaban tidak boleh null."
            );
        }

        if (timeSpentSeconds != null && timeSpentSeconds < 0) {
            throw new IllegalArgumentException(
                    "Waktu pengerjaan tidak boleh negatif."
            );
        }

        validateAnswers(questionId, answers);

        String checkSQL =
                "SELECT s.session_status " +
                "FROM quiz_sessions s " +
                "JOIN quiz_session_questions q " +
                "ON s.session_id = q.session_id " +
                "WHERE s.session_id = ? AND q.question_id = ? " +
                "FOR UPDATE";

        String deleteSQL =
                "DELETE FROM quiz_answers " +
                "WHERE session_id = ? AND question_id = ?";

        String insertSQL =
                "INSERT INTO quiz_answers " +
                "(session_id, question_id, question_item_id, " +
                "selected_option_id, answer_text, is_correct, " +
                "score_awarded, time_spent_seconds) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String updateStatusSQL =
                "UPDATE quiz_session_questions " +
                "SET question_status = ?, " +
                "answered_at = CASE WHEN ? = 'ANSWERED' " +
                "THEN CURRENT_TIMESTAMP ELSE NULL END " +
                "WHERE session_id = ? AND question_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                             connection.prepareStatement(checkSQL)) {

                    statement.setLong(1, sessionId);
                    statement.setLong(2, questionId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Soal tidak terdaftar pada sesi kuis ini."
                            );
                        }

                        if (!"IN_PROGRESS".equals(
                                resultSet.getString("session_status"))) {

                            throw new SQLException(
                                    "Sesi kuis sudah tidak aktif."
                            );
                        }
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteSQL)) {

                    statement.setLong(1, sessionId);
                    statement.setLong(2, questionId);

                    statement.executeUpdate();
                }

                if (!answers.isEmpty()) {

                    try (PreparedStatement statement =
                                 connection.prepareStatement(insertSQL)) {

                        for (int i = 0; i < answers.size(); i++) {

                            QuizAnswer answer = answers.get(i);

                            statement.setLong(1, sessionId);
                            statement.setLong(2, questionId);

                            if (answer.getQuestionItemId() == null) {
                                statement.setNull(3, Types.BIGINT);
                            } else {
                                statement.setLong(
                                        3,
                                        answer.getQuestionItemId()
                                );
                            }

                            if (answer.getSelectedOptionId() == null) {
                                statement.setNull(4, Types.BIGINT);
                            } else {
                                statement.setLong(
                                        4,
                                        answer.getSelectedOptionId()
                                );
                            }

                            statement.setString(
                                    5,
                                    answer.getAnswerText()
                            );

                            statement.setBoolean(
                                    6,
                                    answer.isCorrect()
                            );

                            statement.setBigDecimal(
                                    7,
                                    answer.getScoreAwarded()
                            );

                            if (i == 0 && timeSpentSeconds != null) {
                                statement.setInt(8, timeSpentSeconds);
                            } else {
                                statement.setNull(8, Types.INTEGER);
                            }

                            statement.addBatch();
                        }

                        int[] results = statement.executeBatch();

                        if (results.length != answers.size()) {
                            throw new SQLException(
                                    "Jumlah jawaban yang tersimpan tidak sesuai."
                            );
                        }

                        for (int result : results) {

                            if (result == Statement.EXECUTE_FAILED) {
                                throw new SQLException(
                                        "Gagal menyimpan jawaban kuis."
                                );
                            }
                        }
                    }
                }

                String status = answers.isEmpty()
                        ? "SKIPPED" : "ANSWERED";

                try (PreparedStatement statement =
                             connection.prepareStatement(updateStatusSQL)) {

                    statement.setString(1, status);
                    statement.setString(2, status);
                    statement.setLong(3, sessionId);
                    statement.setLong(4, questionId);

                    statement.executeUpdate();
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    private void validateSessionData(
            long userId,
            int categoryId,
            int levelId,
            List<Question> questions) {

        if (userId <= 0 || categoryId <= 0 || levelId <= 0) {
            throw new IllegalArgumentException(
                    "ID pengguna, kategori, dan level harus valid."
            );
        }

        if (questions == null || questions.size() != TOTAL_QUESTIONS) {
            throw new IllegalArgumentException(
                    "Satu sesi kuis harus memiliki tepat 10 soal."
            );
        }

        Set<Long> questionIds = new HashSet<>();

        for (Question question : questions) {

            if (question == null) {
                throw new IllegalArgumentException(
                        "Daftar soal tidak boleh berisi nilai null."
                );
            }

            if (question.getQuestionId() <= 0) {
                throw new IllegalArgumentException(
                        "ID soal tidak valid."
                );
            }

            if (question.getCategoryId() != categoryId ||
                question.getLevelId() != levelId) {

                throw new IllegalArgumentException(
                        "Soal tidak sesuai dengan kategori dan level sesi."
                );
            }

            if (!questionIds.add(question.getQuestionId())) {
                throw new IllegalArgumentException(
                        "Terdapat ID soal yang duplikat."
                );
            }
        }
    }

    private void validateAnswers(
            long questionId,
            List<QuizAnswer> answers) {

        Set<String> uniqueAnswers = new HashSet<>();

        for (QuizAnswer answer : answers) {

            if (answer == null ||
                answer.getQuestionId() != questionId) {

                throw new IllegalArgumentException(
                        "Jawaban harus merujuk pada soal yang sama."
                );
            }

            if (answer.getScoreAwarded() == null) {
                throw new IllegalArgumentException(
                        "Skor jawaban tidak boleh null."
                );
            }

            if (answer.getQuestionItemId() != null &&
                answer.getQuestionItemId() <= 0) {

                throw new IllegalArgumentException(
                        "ID butir soal tidak valid."
                );
            }

            if (answer.getSelectedOptionId() != null &&
                answer.getSelectedOptionId() <= 0) {

                throw new IllegalArgumentException(
                        "ID pilihan jawaban tidak valid."
                );
            }

            boolean hasOption = answer.getSelectedOptionId() != null;
            boolean hasText = answer.getAnswerText() != null &&
                    !answer.getAnswerText().isBlank();

            if (!hasOption && !hasText) {
                throw new IllegalArgumentException(
                        "Jawaban harus memiliki opsi terpilih atau teks jawaban."
                );
            }

            if (hasOption && hasText) {
                throw new IllegalArgumentException(
                        "Jawaban tidak boleh sekaligus berupa opsi dan teks."
                );
            }

            String key =
                    answer.getQuestionItemId() + ":" +
                    answer.getSelectedOptionId() + ":" +
                    answer.getAnswerText();

            if (!uniqueAnswers.add(key)) {
                throw new IllegalArgumentException(
                        "Terdapat jawaban yang duplikat."
                );
            }
        }
    }

    private BigDecimal calculateMaxScore(List<Question> questions) {

        BigDecimal maxScore = BigDecimal.ZERO;

        for (Question question : questions) {

            if (question.getDefaultScore() == null) {
                throw new IllegalArgumentException(
                        "Nilai maksimal soal tidak boleh null."
                );
            }

            maxScore = maxScore.add(question.getDefaultScore());
        }

        return maxScore;
    }
}
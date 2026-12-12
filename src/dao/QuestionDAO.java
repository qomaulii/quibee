
package dao;

import database.DatabaseConnection;
import model.AnswerOption;
import model.Question;
import model.QuestionItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuestionDAO {

    private static final String SELECT_QUESTIONS =
            "SELECT question_id, category_id, level_id, stimulus_id, " +
            "question_number, question_type, question_text, " +
            "question_image_path, explanation, default_score, " +
            "negative_score, estimated_time_seconds " +
            "FROM questions " +
            "WHERE category_id = ? AND level_id = ? AND is_active = 1 " +
            "ORDER BY question_number ASC";

    public List<Question> getQuestionsByCategoryAndLevel(
            int categoryId, int levelId) throws SQLException {

        if (categoryId <= 0 || levelId <= 0) {
            throw new IllegalArgumentException(
                    "ID kategori dan level harus lebih dari 0."
            );
        }

        Map<Long, Question> questionMap = new LinkedHashMap<>();
        Map<Long, QuestionItem> itemMap = new LinkedHashMap<>();

        try (Connection connection = DatabaseConnection.getConnection()) {

            try (PreparedStatement statement =
                         connection.prepareStatement(SELECT_QUESTIONS)) {

                statement.setInt(1, categoryId);
                statement.setInt(2, levelId);

                try (ResultSet resultSet = statement.executeQuery()) {

                    while (resultSet.next()) {

                        long stimulusValue = resultSet.getLong("stimulus_id");
                        Long stimulusId = resultSet.wasNull()
                                ? null : stimulusValue;

                        int estimatedValue =
                                resultSet.getInt("estimated_time_seconds");

                        Integer estimatedTime = resultSet.wasNull()
                                ? null : estimatedValue;

                        Question question = new Question(
                                resultSet.getLong("question_id"),
                                resultSet.getInt("category_id"),
                                resultSet.getInt("level_id"),
                                stimulusId,
                                resultSet.getInt("question_number"),
                                resultSet.getString("question_type"),
                                resultSet.getString("question_text"),
                                resultSet.getString("question_image_path"),
                                resultSet.getString("explanation"),
                                resultSet.getBigDecimal("default_score"),
                                resultSet.getBigDecimal("negative_score"),
                                estimatedTime
                        );

                        questionMap.put(
                                question.getQuestionId(), question
                        );
                    }
                }
            }

            if (!questionMap.isEmpty()) {
                itemMap = loadQuestionItems(connection, questionMap);
                loadAnswerOptions(connection, questionMap, itemMap);
            }
        }

        return new ArrayList<>(questionMap.values());
    }

    private Map<Long, QuestionItem> loadQuestionItems(
            Connection connection,
            Map<Long, Question> questionMap) throws SQLException {

        Map<Long, QuestionItem> itemMap = new LinkedHashMap<>();

        String placeholders = createPlaceholders(questionMap.size());

        String sql =
                "SELECT item_id, question_id, item_number, " +
                "item_text, item_image_path " +
                "FROM question_items " +
                "WHERE question_id IN (" + placeholders + ") " +
                "ORDER BY question_id ASC, item_number ASC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            bindQuestionIds(statement, questionMap);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    long questionId = resultSet.getLong("question_id");
                    Question question = questionMap.get(questionId);

                    if (question == null) {
                        continue;
                    }

                    QuestionItem item = new QuestionItem(
                            resultSet.getLong("item_id"),
                            resultSet.getInt("item_number"),
                            resultSet.getString("item_text"),
                            resultSet.getString("item_image_path")
                    );

                    question.addQuestionItem(item);
                    itemMap.put(item.getItemId(), item);
                }
            }
        }

        return itemMap;
    }

    private void loadAnswerOptions(
            Connection connection,
            Map<Long, Question> questionMap,
            Map<Long, QuestionItem> itemMap) throws SQLException {

        String placeholders = createPlaceholders(questionMap.size());

        String sql =
                "SELECT option_id, question_id, question_item_id, " +
                "option_label, option_text, image_path, " +
                "is_correct, display_order " +
                "FROM answer_options " +
                "WHERE question_id IN (" + placeholders + ") " +
                "AND option_label <> 'ANSWER_KEY' " +
                "AND display_order > 0 " +
                "ORDER BY question_id ASC, " +
                "question_item_id ASC, display_order ASC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            bindQuestionIds(statement, questionMap);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    long questionId = resultSet.getLong("question_id");
                    Question question = questionMap.get(questionId);

                    if (question == null) {
                        continue;
                    }

                    long itemValue =
                            resultSet.getLong("question_item_id");

                    Long questionItemId = resultSet.wasNull()
                            ? null : itemValue;

                    AnswerOption option = new AnswerOption(
                            resultSet.getLong("option_id"),
                            questionItemId,
                            resultSet.getString("option_label"),
                            resultSet.getString("option_text"),
                            resultSet.getString("image_path"),
                            resultSet.getBoolean("is_correct"),
                            resultSet.getInt("display_order")
                    );

                    if (questionItemId == null) {
                        question.addAnswerOption(option);
                    } else {
                        QuestionItem item = itemMap.get(questionItemId);

                        if (item == null) {
                            throw new SQLException(
                                    "Butir soal tidak ditemukan untuk pilihan " +
                                    option.getOptionLabel()
                            );
                        }

                        item.addAnswerOption(option);
                    }
                }
            }
        }
    }

    private void bindQuestionIds(
            PreparedStatement statement,
            Map<Long, Question> questionMap) throws SQLException {

        int parameterIndex = 1;

        for (Long questionId : questionMap.keySet()) {
            statement.setLong(parameterIndex++, questionId);
        }
    }

    private String createPlaceholders(int count) {
        return String.join(
                ", ",
                Collections.nCopies(count, "?")
        );
    }
}

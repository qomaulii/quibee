
package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {

    private final long questionId;
    private final int categoryId;
    private final int levelId;
    private final Long stimulusId;
    private final int questionNumber;
    private final String questionType;
    private final String questionText;
    private final String questionImagePath;
    private final String explanation;
    private final BigDecimal defaultScore;
    private final BigDecimal negativeScore;
    private final Integer estimatedTimeSeconds;

    private final List<AnswerOption> answerOptions;
    private final List<QuestionItem> questionItems;

    public Question(long questionId, int categoryId, int levelId,
                    Long stimulusId, int questionNumber,
                    String questionType, String questionText,
                    String questionImagePath, String explanation,
                    BigDecimal defaultScore, BigDecimal negativeScore,
                    Integer estimatedTimeSeconds) {

        this.questionId = questionId;
        this.categoryId = categoryId;
        this.levelId = levelId;
        this.stimulusId = stimulusId;
        this.questionNumber = questionNumber;
        this.questionType = questionType;
        this.questionText = questionText;
        this.questionImagePath = questionImagePath;
        this.explanation = explanation;
        this.defaultScore = defaultScore;
        this.negativeScore = negativeScore;
        this.estimatedTimeSeconds = estimatedTimeSeconds;

        this.answerOptions = new ArrayList<>();
        this.questionItems = new ArrayList<>();
    }

    public void addAnswerOption(AnswerOption option) {
        if (option != null) {
            answerOptions.add(option);
        }
    }

    public void addQuestionItem(QuestionItem item) {
        if (item != null) {
            questionItems.add(item);
        }
    }

    public long getQuestionId() {
        return questionId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getLevelId() {
        return levelId;
    }

    public Long getStimulusId() {
        return stimulusId;
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public String getQuestionType() {
        return questionType;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getQuestionImagePath() {
        return questionImagePath;
    }

    public String getExplanation() {
        return explanation;
    }

    public BigDecimal getDefaultScore() {
        return defaultScore;
    }

    public BigDecimal getNegativeScore() {
        return negativeScore;
    }

    public Integer getEstimatedTimeSeconds() {
        return estimatedTimeSeconds;
    }

    public List<AnswerOption> getAnswerOptions() {
        return Collections.unmodifiableList(answerOptions);
    }

    public List<QuestionItem> getQuestionItems() {
        return Collections.unmodifiableList(questionItems);
    }
}

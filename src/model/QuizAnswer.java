package model;

import java.math.BigDecimal;

public class QuizAnswer {

    private final long questionId;
    private final Long questionItemId;
    private final Long selectedOptionId;
    private final String answerText;
    private final boolean correct;
    private final BigDecimal scoreAwarded;

    public QuizAnswer(long questionId,
                      Long questionItemId,
                      Long selectedOptionId,
                      String answerText,
                      boolean correct,
                      BigDecimal scoreAwarded) {

        this.questionId = questionId;
        this.questionItemId = questionItemId;
        this.selectedOptionId = selectedOptionId;
        this.answerText = answerText;
        this.correct = correct;
        this.scoreAwarded = scoreAwarded;
    }

    public long getQuestionId() {
        return questionId;
    }

    public Long getQuestionItemId() {
        return questionItemId;
    }

    public Long getSelectedOptionId() {
        return selectedOptionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public boolean isCorrect() {
        return correct;
    }

    public BigDecimal getScoreAwarded() {
        return scoreAwarded;
    }
}
package model;

import java.math.BigDecimal;

public class QuizSession {

    private final long sessionId;
    private final long userId;
    private final int categoryId;
    private final int levelId;
    private final int attemptNumber;
    private final String sessionStatus;
    private final int totalQuestions;
    private final BigDecimal maxScore;

    public QuizSession(long sessionId, long userId,
                       int categoryId, int levelId,
                       int attemptNumber, String sessionStatus,
                       int totalQuestions, BigDecimal maxScore) {

        this.sessionId = sessionId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.levelId = levelId;
        this.attemptNumber = attemptNumber;
        this.sessionStatus = sessionStatus;
        this.totalQuestions = totalQuestions;
        this.maxScore = maxScore;
    }

    public long getSessionId() {
        return sessionId;
    }

    public long getUserId() {
        return userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getLevelId() {
        return levelId;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public String getSessionStatus() {
        return sessionStatus;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }
}
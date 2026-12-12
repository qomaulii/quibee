
package model;

public class AnswerOption {

    private final long optionId;
    private final Long questionItemId;
    private final String optionLabel;
    private final String optionText;
    private final String imagePath;
    private final boolean correct;
    private final int displayOrder;

    public AnswerOption(long optionId, Long questionItemId,
                        String optionLabel, String optionText,
                        String imagePath, boolean correct,
                        int displayOrder) {
        this.optionId = optionId;
        this.questionItemId = questionItemId;
        this.optionLabel = optionLabel;
        this.optionText = optionText;
        this.imagePath = imagePath;
        this.correct = correct;
        this.displayOrder = displayOrder;
    }

    public long getOptionId() {
        return optionId;
    }

    public Long getQuestionItemId() {
        return questionItemId;
    }

    public String getOptionLabel() {
        return optionLabel;
    }

    public String getOptionText() {
        return optionText;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}

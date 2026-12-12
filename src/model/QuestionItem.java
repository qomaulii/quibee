
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionItem {

    private final long itemId;
    private final int itemNumber;
    private final String itemText;
    private final String itemImagePath;
    private final List<AnswerOption> answerOptions;

    public QuestionItem(long itemId, int itemNumber,
                        String itemText, String itemImagePath) {
        this.itemId = itemId;
        this.itemNumber = itemNumber;
        this.itemText = itemText;
        this.itemImagePath = itemImagePath;
        this.answerOptions = new ArrayList<>();
    }

    public void addAnswerOption(AnswerOption option) {
        if (option != null) {
            answerOptions.add(option);
        }
    }

    public long getItemId() {
        return itemId;
    }

    public int getItemNumber() {
        return itemNumber;
    }

    public String getItemText() {
        return itemText;
    }

    public String getItemImagePath() {
        return itemImagePath;
    }

    public List<AnswerOption> getAnswerOptions() {
        return Collections.unmodifiableList(answerOptions);
    }
}

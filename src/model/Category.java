
package model;

public class Category {

    private final int categoryId;
    private final String categoryCode;
    private final String categoryName;
    private final String description;

    public Category(int categoryId, String categoryCode, String categoryName, String description) {
        this.categoryId = categoryId;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return categoryName;
    }
}

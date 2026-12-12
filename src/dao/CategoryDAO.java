package dao;

import database.DatabaseConnection;
import model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private static final String SELECT_ACTIVE_CATEGORIES =
            "SELECT category_id, category_code, category_name, description " +
            "FROM categories " +
            "WHERE is_active = 1 " +
            "ORDER BY category_id ASC";

    public List<Category> getAllActiveCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT_ACTIVE_CATEGORIES);
            ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Category category = new Category(
                        resultSet.getInt("category_id"),
                        resultSet.getString("category_code"),
                        resultSet.getString("category_name"),
                        resultSet.getString("description")
                );

                categories.add(category);
            }
        }

        return categories;
    }
}

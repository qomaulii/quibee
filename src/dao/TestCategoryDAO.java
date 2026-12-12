
package dao;

import model.Category;

import java.sql.SQLException;
import java.util.List;

public class TestCategoryDAO {

    public static void main(String[] args) {

        CategoryDAO categoryDAO = new CategoryDAO();

        try {

            List<Category> categories = categoryDAO.getAllActiveCategories();

            System.out.println("DAFTAR KATEGORI QUIBEE");
            System.out.println("======================");

            for (Category category : categories) {
                System.out.println(
                        category.getCategoryId() + " - " +
                        category.getCategoryName() + " (" +
                        category.getCategoryCode() + ")"
                );
            }

            System.out.println("======================");
            System.out.println("Total kategori: " + categories.size());

        } catch (SQLException e) {

            System.out.println("Gagal mengambil data kategori.");
            e.printStackTrace();
        }
    }
}

import dao.*;
import database.DatabaseConnection;
import java.sql.*;
import java.util.*;
import model.*;

public class TestQuizDAO {

    public static void main(String[] args) {

        try {
            long userId = 0;

            String sql = "SELECT user_id FROM users WHERE display_name = ? ORDER BY user_id DESC LIMIT 1";

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, "QUIBEE_TEST");

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        userId = resultSet.getLong("user_id");
                    }
                }
            }

            if (userId == 0) {
                System.out.println("Pengguna pengujian tidak ditemukan.");
                return;
            }

            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> questions = questionDAO.getQuestionsByCategoryAndLevel(2, 4);

            System.out.println("Jumlah soal ditemukan: " + questions.size());

            QuizDAO quizDAO = new QuizDAO();
            QuizSession session = quizDAO.createSession(userId, 2, 4, questions);

            System.out.println("Sesi kuis berhasil dibuat.");
            System.out.println("Session ID: " + session.getSessionId());
            System.out.println("User ID: " + session.getUserId());
            System.out.println("Category ID: " + session.getCategoryId());
            System.out.println("Level ID: " + session.getLevelId());
            System.out.println("Jumlah soal: " + session.getTotalQuestions());
            System.out.println("Status: " + session.getSessionStatus());
            System.out.println("Skor maksimal: " + session.getMaxScore());

        } catch (SQLException e) {
            System.out.println("Pengujian gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
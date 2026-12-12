
package dao;

import java.sql.SQLException;
import java.util.List;
import model.AnswerOption;
import model.Question;
import model.QuestionItem;

public class TestQuestionDAO {

    public static void main(String[] args) {

        QuestionDAO questionDAO = new QuestionDAO();

        int categoryId = 1;
        int levelId = 35;

        try {

            List<Question> questions =
                    questionDAO.getQuestionsByCategoryAndLevel(
                            categoryId, levelId
                    );

            System.out.println("===== DATA SOAL QUIBEE =====");
            System.out.println("Kategori ID : " + categoryId);
            System.out.println("Level ID    : " + levelId);
            System.out.println("Total Soal  : " + questions.size());

            for (Question question : questions) {

                System.out.println();
                System.out.println("--------------------------------");
                System.out.println(
                        "Nomor Soal : " + question.getQuestionNumber()
                );
                System.out.println(
                        "Tipe Soal  : " + question.getQuestionType()
                );
                System.out.println(
                        "Pertanyaan : " + question.getQuestionText()
                );

                if (!question.getAnswerOptions().isEmpty()) {

                    System.out.println("Pilihan Jawaban:");

                    for (AnswerOption option :
                            question.getAnswerOptions()) {

                        System.out.println(
                                option.getOptionLabel() + ". " +
                                option.getOptionText()
                        );
                    }
                }

                if (!question.getQuestionItems().isEmpty()) {

                    System.out.println("Butir Pernyataan:");

                    for (QuestionItem item :
                            question.getQuestionItems()) {

                        System.out.println(
                                item.getItemNumber() + ". " +
                                item.getItemText()
                        );

                        for (AnswerOption option :
                                item.getAnswerOptions()) {

                            System.out.println(
                                    "   " + option.getOptionLabel() + ". " +
                                    option.getOptionText()
                            );
                        }
                    }
                }
            }

            System.out.println();
            System.out.println("==============================");
            System.out.println("Pengujian QuestionDAO selesai.");

        } catch (SQLException e) {

            System.out.println("Gagal mengambil data soal.");
            e.printStackTrace();
        }
    }
}

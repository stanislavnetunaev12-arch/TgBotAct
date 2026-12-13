import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Модульные тесты класса {@link QuestionStorage}.
 */
class QuestionStorageTest {
    /**
     * Проверяет, что в банке есть тематические категории с вопросами.
     */
    @Test
    @DisplayName("Банк содержит категории «Логика», «Слова» и «IT»")
    void bankContainsCategories() {
        QuestionStorage storage = new QuestionStorage();

        Assertions.assertTrue(storage.getCategories().contains("Логика"));
        Assertions.assertTrue(storage.getCategories().contains("Слова"));
        Assertions.assertTrue(storage.getCategories().contains("IT"));
        Assertions.assertEquals(5, storage.getTestSizeForCategory("Логика"));
        Assertions.assertEquals(5, storage.getTestSizeForCategory("Слова"));
        Assertions.assertEquals(5, storage.getTestSizeForCategory("IT"));
    }

    /**
     * Проверяет, что тест по категории не выходит за пределы категории.
     */
    @Test
    @DisplayName("Тест по категории состоит только из её вопросов")
    void categoryTestContainsOnlyCategoryQuestions() {
        QuestionStorage storage = new QuestionStorage();

        List<Integer> questionIds = storage.createTestQuestionIds("IT", new Random(1));

        Assertions.assertEquals(5, questionIds.size());
        for (Integer questionId : questionIds) {
            Assertions.assertEquals("IT", storage.getQuestionById(questionId).getCategory());
        }
    }

    /**
     * Проверяет, что случайный микс выбирает пять разных вопросов.
     */
    @Test
    @DisplayName("Случайный микс выбирает пять уникальных вопросов")
    void randomMixContainsFiveUniqueQuestions() {
        QuestionStorage storage = new QuestionStorage();

        List<Integer> questionIds = storage.createTestQuestionIds(
                QuestionStorage.RANDOM_MIX_CATEGORY, new Random(42));
        Set<Integer> uniqueIds = new HashSet<Integer>(questionIds);

        Assertions.assertEquals(5, questionIds.size());
        Assertions.assertEquals(5, uniqueIds.size());
        for (Integer questionId : questionIds) {
            Assertions.assertNotNull(storage.getQuestionById(questionId));
        }
    }

    /**
     * Проверяет, что повторяющиеся идентификаторы запрещены.
     */
    @Test
    @DisplayName("Хранилище не принимает повторяющиеся идентификаторы")
    void duplicateIdsAreRejected() {
        List<Question> questions = new ArrayList<Question>();
        questions.add(new Question(1, "Первый вопрос", "ответ", "Логика", "подсказка"));
        questions.add(new Question(1, "Второй вопрос", "ответ", "Логика", "подсказка"));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new QuestionStorage(questions));
    }
}

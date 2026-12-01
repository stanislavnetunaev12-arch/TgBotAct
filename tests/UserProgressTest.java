import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;


/**
 * Модульные тесты класса {@link UserProgress}.
 */
class UserProgressTest {
    /**
     * Проверяет подсчёт ответов, уникальных вопросов и рейтинга.
     */
    @Test
    @DisplayName("Статистика учитывает повторные ответы на один вопрос только один раз")
    void recordAnswerUpdatesCounters() {
        UserProgress user = new UserProgress(1L, "Анна");

        user.recordAnswer(true, 0);
        user.recordAnswer(false, 0);
        user.recordAnswer(true, 1);

        Assertions.assertEquals(2, user.getCorrectAnswers());
        Assertions.assertEquals(3, user.getTotalAnswers());
        Assertions.assertEquals(2, user.getCompletedQuestionsCount());
        Assertions.assertEquals(66, user.getRating());
    }

    /**
     * Проверяет, что рейтинг без ответов равен нулю.
     */
    @Test
    @DisplayName("Рейтинг без ответов равен нулю")
    void ratingIsZeroWithoutAnswers() {
        UserProgress user = new UserProgress(1L, "Анна");

        Assertions.assertEquals(0, user.getRating());
    }

    /**
     * Проверяет переход к следующему вопросу и возврат к первому.
     */
    @Test
    @DisplayName("Индекс вопроса увеличивается и возвращается к нулю на последнем")
    void advanceQuestionWrapsAround() {
        UserProgress user = new UserProgress(1L, "Анна", 4, 0, 0, Collections.<Integer>emptySet());

        user.advanceQuestion(5);
        Assertions.assertEquals(0, user.getCurrentQuestionIndex());

        user.advanceQuestion(5);
        Assertions.assertEquals(1, user.getCurrentQuestionIndex());
    }

    /**
     * Проверяет, что пустое имя не заменяет сохранённое.
     */
    @Test
    @DisplayName("Пустое имя пользователя игнорируется")
    void blankDisplayNameIsIgnored() {
        UserProgress user = new UserProgress(1L, "Анна");

        user.updateDisplayName("   ");

        Assertions.assertEquals("Анна", user.getDisplayName());
        Assertions.assertTrue(user.getCompletedQuestionIndexes().isEmpty());
    }
}

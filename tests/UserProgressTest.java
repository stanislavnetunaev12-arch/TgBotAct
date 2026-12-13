import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

/**
 * Модульные тесты класса {@link UserProgress}.
 */
class UserProgressTest {
    /**
     * Проверяет подсчёт баллов, ответов и рейтинга.
     */
    @Test
    @DisplayName("Правильные и неправильные ответы обновляют статистику")
    void recordAnswerUpdatesCounters() {
        UserProgress user = new UserProgress(1L, "Анна");
        user.startTest("Логика", List.of(1, 2, 3));

        user.recordCorrectAnswer(1, 100);
        user.recordWrongAnswer(1);
        user.recordCorrectAnswer(2, 70);

        Assertions.assertEquals(2, user.getCorrectAnswers());
        Assertions.assertEquals(3, user.getTotalAnswers());
        Assertions.assertEquals(170, user.getTotalPoints());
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
     * Проверяет штраф за подсказки.
     */
    @Test
    @DisplayName("Баллы за вопрос зависят от числа подсказок")
    void pointsDependOnHints() {
        UserProgress user = new UserProgress(1L, "Анна");
        user.startTest("Логика", List.of(1));

        Assertions.assertEquals(100, user.getPointsForCurrentQuestion());
        Assertions.assertEquals(1, user.requestHint());
        Assertions.assertEquals(70, user.getPointsForCurrentQuestion());
        Assertions.assertEquals(2, user.requestHint());
        Assertions.assertEquals(40, user.getPointsForCurrentQuestion());
        Assertions.assertEquals(2, user.requestHint());
    }

    /**
     * Проверяет переход к следующему вопросу и сброс счетчиков.
     */
    @Test
    @DisplayName("Переход к следующему вопросу сбрасывает подсказки и ошибки")
    void advanceResetsCounters() {
        UserProgress user = new UserProgress(1L, "Анна");
        user.startTest("Логика", List.of(1, 2));
        user.requestHint();
        user.recordWrongAnswer(1);

        boolean finished = user.advanceSession();

        Assertions.assertFalse(finished);
        Assertions.assertEquals(1, user.getSessionPosition());
        Assertions.assertEquals(0, user.getHintsUsed());
        Assertions.assertEquals(0, user.getConsecutiveErrors());
        Assertions.assertEquals(2, user.getCurrentQuestionId());
    }

    /**
     * Проверяет завершение теста и запись итогов категории.
     */
    @Test
    @DisplayName("Завершение теста сохраняет итоги категории")
    void finishedTestStoresCategoryResult() {
        UserProgress user = new UserProgress(1L, "Анна");
        user.startTest("IT", List.of(1, 2));
        user.recordCorrectAnswer(1, 100);
        user.advanceSession();
        user.recordSkip(2);
        boolean finished = user.advanceSession();

        Assertions.assertTrue(finished);
        Assertions.assertTrue(user.isSessionFinished());
        Assertions.assertEquals(1, user.getCategoryProgress("IT").getLastCorrectAnswers());
        Assertions.assertEquals(2, user.getCategoryProgress("IT").getLastTotalQuestions());
        Assertions.assertEquals(100, user.getCategoryProgress("IT").getTotalPoints());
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

    /**
     * Проверяет, что пустая категория заменяется категорией по умолчанию.
     */
    @Test
    @DisplayName("Пустая категория заменяется значением по умолчанию")
    void blankCategoryUsesDefault() {
        UserProgress user = new UserProgress(1L, "Анна", 0, 0, 0, Collections.<Integer>emptySet(),
                " ", "", Collections.<Integer>emptyList(), 0, 0, 0, false, 0, 0,
                Collections.emptyMap());

        Assertions.assertEquals(UserProgress.DEFAULT_CATEGORY, user.getSelectedCategory());
    }
}

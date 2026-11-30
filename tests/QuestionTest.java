import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты класса {@link Question}.
 */
class QuestionTest {
    /**
     * Проверяет, что регистр и лишние пробелы не влияют на результат.
     */
    @Test
    @DisplayName("Ответ сравнивается без учёта регистра и пробелов")
    void checkAnswerIgnoresCaseAndSpaces() {
        Question question = new Question("Что идёт без ног?", "время");

        assertTrue(question.checkAnswer("ВРЕМЯ"));
        assertTrue(question.checkAnswer("  время  "));
    }

    /**
     * Проверяет, что неверный и пустой ответы отвергаются.
     */
    @Test
    @DisplayName("Неверный, пустой и отсутствующий ответ не принимаются")
    void checkAnswerRejectsWrongAnswers() {
        Question question = new Question("Что идёт без ног?", "время");

        assertFalse(question.checkAnswer("месяц"));
        assertFalse(question.checkAnswer("   "));
        assertFalse(question.checkAnswer(null));
    }

    /**
     * Проверяет, что текст и ответ доступны через геттеры.
     */
    @Test
    @DisplayName("Геттеры возвращают текст загадки и ответ")
    void gettersReturnValues() {
        Question question = new Question("Загадка", "ответ");

        assertEquals("Загадка", question.getQuestion());
        assertEquals("ответ", question.getAnswer());
    }
}

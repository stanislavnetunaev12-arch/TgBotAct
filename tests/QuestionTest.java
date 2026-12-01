import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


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

        Assertions.assertTrue(question.checkAnswer("ВРЕМЯ"));
        Assertions.assertTrue(question.checkAnswer("  время  "));
    }

    /**
     * Проверяет, что неверный и пустой ответы отвергаются.
     */
    @Test
    @DisplayName("Неверный, пустой и отсутствующий ответ не принимаются")
    void checkAnswerRejectsWrongAnswers() {
        Question question = new Question("Что идёт без ног?", "время");

        Assertions.assertFalse(question.checkAnswer("месяц"));
        Assertions.assertFalse(question.checkAnswer("   "));
        Assertions.assertFalse(question.checkAnswer(null));
    }

    /**
     * Проверяет, что текст и ответ доступны через геттеры.
     */
    @Test
    @DisplayName("Геттеры возвращают текст загадки и ответ")
    void gettersReturnValues() {
        Question question = new Question("Загадка", "ответ");

        Assertions.assertEquals("Загадка", question.getQuestion());
        Assertions.assertEquals("ответ", question.getAnswer());
    }
}

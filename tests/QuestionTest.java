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
     * Проверяет, что текст, ответ, категория и подсказка доступны через геттеры.
     */
    @Test
    @DisplayName("Геттеры возвращают данные загадки")
    void gettersReturnValues() {
        Question question = new Question(7, "Загадка", "ответ", "IT", "Это подсказка.");

        Assertions.assertEquals(7, question.getId());
        Assertions.assertEquals("Загадка", question.getQuestion());
        Assertions.assertEquals("ответ", question.getAnswer());
        Assertions.assertEquals("IT", question.getCategory());
        Assertions.assertEquals("Это подсказка.", question.getFirstHint());
    }

    /**
     * Проверяет построение маски ответа с открытыми первой и последней буквами.
     */
    @Test
    @DisplayName("Вторая подсказка показывает длину слова и маску")
    void secondHintShowsMaskedAnswer() {
        Question question = new Question(3, "Загадка", "яма", "Логика", "Углубление.");

        Assertions.assertEquals(3, question.getAnswerLength());
        Assertions.assertEquals("я*а", question.getAnswerMask());
        Assertions.assertEquals("Слово из 3 букв: я*а", question.getSecondHint());
    }

    /**
     * Проверяет общую подсказку, если авторская не задана.
     */
    @Test
    @DisplayName("Без авторской подсказки возвращается общий совет")
    void missingHintReturnsDefaultAdvice() {
        Question question = new Question("Загадка", "ответ");

        Assertions.assertTrue(question.getFirstHint().contains("Подумай"));
    }
}

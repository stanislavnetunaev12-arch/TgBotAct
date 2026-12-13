import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Модульные тесты класса {@link QuestionBankLoader}.
 */
class QuestionBankLoaderTest {
    /**
     * Проверяет загрузку корректных записей и автоматический подбор идентификатора.
     */
    @Test
    @DisplayName("Загрузчик читает корректные загадки и назначает id без идентификатора")
    void parsesValidQuestionsAndAssignsMissingIds() {
        String json = "{\"questions\":["
                + "{\"id\":1,\"question\":\"Вопрос 1\",\"answer\":\"ответ\",\"category\":\"Логика\","
                + "\"hint\":\"подсказка\"},"
                + "{\"question\":\"Вопрос 2\",\"answer\":\"ответ 2\",\"category\":\"IT\"},"
                + "{\"id\":5,\"question\":\"Вопрос 3\",\"answer\":\"ответ 3\",\"category\":\"Слова\"}"
                + "]}";

        List<Question> questions = new QuestionBankLoader(new JsonParser()).parse(json);

        Assertions.assertEquals(3, questions.size());
        Assertions.assertEquals(1, questions.get(0).getId());
        Assertions.assertEquals("подсказка", questions.get(0).getFirstHint());
        Assertions.assertEquals(2, questions.get(1).getId());
        Assertions.assertEquals("IT", questions.get(1).getCategory());
        Assertions.assertEquals(5, questions.get(2).getId());
        Assertions.assertEquals("Слова", questions.get(2).getCategory());
    }

    /**
     * Проверяет, что записи без обязательных полей, с плохим id и дублем пропускаются.
     */
    @Test
    @DisplayName("Некорректные записи пропускаются, корректные загружаются")
    void skipsInvalidRecords() {
        String json = "{\"questions\":["
                + "{\"id\":1,\"answer\":\"ответ\",\"category\":\"Логика\"},"
                + "{\"id\":2,\"question\":\"Вопрос\",\"category\":\"Логика\"},"
                + "{\"id\":3,\"question\":\"Вопрос\",\"answer\":\"ответ\"},"
                + "{\"id\":4,\"question\":\"Вопрос\",\"answer\":\"ответ\",\"category\":\"Логика\"},"
                + "{\"id\":4,\"question\":\"Дубль\",\"answer\":\"ответ\",\"category\":\"IT\"},"
                + "{\"id\":-7,\"question\":\"Вопрос\",\"answer\":\"ответ\",\"category\":\"IT\"},"
                + "\"не объект\""
                + "]}";

        List<Question> questions = new QuestionBankLoader(new JsonParser()).parse(json);

        Assertions.assertEquals(1, questions.size());
        Assertions.assertEquals(4, questions.get(0).getId());
        Assertions.assertEquals("Вопрос", questions.get(0).getQuestion());
    }

    /**
     * Проверяет чтение банка загадок из файла.
     *
     * @param tempDir временная папка теста
     * @throws IOException если файл не удалось создать
     */
    @Test
    @DisplayName("Загрузчик читает банк загадок из файла")
    void loadsQuestionsFromFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("questions.json");
        String json = "{\"questions\":["
                + "{\"id\":10,\"question\":\"Вопрос\",\"answer\":\"ответ\",\"category\":\"Логика\"}"
                + "]}";
        Files.writeString(file, json, StandardCharsets.UTF_8);

        List<Question> questions = new QuestionBankLoader(new JsonParser()).load(file.toString());

        Assertions.assertEquals(1, questions.size());
        Assertions.assertEquals(10, questions.get(0).getId());
        Assertions.assertEquals("ответ", questions.get(0).getAnswer());
    }

    /**
     * Проверяет ошибку при отсутствии массива вопросов.
     */
    @Test
    @DisplayName("Загрузчик требует массив questions в корне JSON")
    void rejectsJsonWithoutQuestionsArray() {
        QuestionBankLoader loader = new QuestionBankLoader(new JsonParser());

        Assertions.assertThrows(IllegalArgumentException.class, () -> loader.parse("{}"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> loader.parse("[]"));
    }
}

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;


/**
 * Модульные тесты класса {@link BotKeyboardFactory}.
 */
class BotKeyboardFactoryTest {
    /**
     * Проверяет, что клавиатура содержит все команды-кнопки и является корректным JSON.
     */
    @Test
    @DisplayName("Клавиатура содержит все кнопки и разбирается как JSON")
    void mainKeyboardContainsAllButtons() {
        String json = new BotKeyboardFactory().getMainKeyboardJson();

        Object parsed = new JsonParser().parse(json);
        Assertions.assertTrue(parsed instanceof Map);
        Map<?, ?> root = (Map<?, ?>) parsed;
        Assertions.assertEquals(Boolean.TRUE, root.get("resize_keyboard"));

        Object keyboard = root.get("keyboard");
        Assertions.assertTrue(keyboard instanceof List);
        List<?> rows = (List<?>) keyboard;
        int buttonCount = 0;
        for (Object row : rows) {
            Assertions.assertTrue(row instanceof List);
            buttonCount += ((List<?>) row).size();
        }

        Assertions.assertEquals(8, buttonCount);
        Assertions.assertTrue(json.contains("Текущий вопрос"));
        Assertions.assertTrue(json.contains("Подсказка"));
        Assertions.assertTrue(json.contains("Пропустить"));
        Assertions.assertTrue(json.contains("Категории"));
        Assertions.assertTrue(json.contains("Статистика"));
        Assertions.assertTrue(json.contains("Рейтинг"));
        Assertions.assertTrue(json.contains("Сбросить прогресс"));
        Assertions.assertTrue(json.contains("Помощь"));
    }
}

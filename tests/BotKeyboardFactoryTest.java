import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertTrue(parsed instanceof Map);
        Map<?, ?> root = (Map<?, ?>) parsed;
        assertEquals(Boolean.TRUE, root.get("resize_keyboard"));

        Object keyboard = root.get("keyboard");
        assertTrue(keyboard instanceof List);
        List<?> rows = (List<?>) keyboard;
        int buttonCount = 0;
        for (Object row : rows) {
            assertTrue(row instanceof List);
            buttonCount += ((List<?>) row).size();
        }

        assertEquals(5, buttonCount);
        assertTrue(json.contains("Текущий вопрос"));
        assertTrue(json.contains("Пропустить"));
        assertTrue(json.contains("Статистика"));
        assertTrue(json.contains("Рейтинг"));
        assertTrue(json.contains("Помощь"));
    }
}

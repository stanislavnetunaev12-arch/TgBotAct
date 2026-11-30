import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты класса {@link JsonParser}.
 */
class JsonParserTest {
    /**
     * Проверяет разбор объекта с разными типами значений.
     */
    @Test
    @DisplayName("Парсер разбирает объект со строками, числами и логическими значениями")
    void parsesObjectWithDifferentValues() {
        Object parsed = new JsonParser().parse("{\"name\":\"bot\",\"value\":5,\"ok\":true,\"missing\":null}");

        assertTrue(parsed instanceof Map);
        Map<?, ?> map = (Map<?, ?>) parsed;
        assertEquals("bot", map.get("name"));
        assertEquals(5L, map.get("value"));
        assertEquals(Boolean.TRUE, map.get("ok"));
        assertNull(map.get("missing"));
    }

    /**
     * Проверяет разбор вложенных массивов и escape-последовательностей.
     */
    @Test
    @DisplayName("Парсер разбирает вложенные массивы и экранированные строки")
    void parsesNestedArraysAndEscapes() {
        Object parsed = new JsonParser().parse("{\"rows\":[[\"a\\\"b\"],[\"line\\nnext\"]]}");

        assertTrue(parsed instanceof Map);
        Object rows = ((Map<?, ?>) parsed).get("rows");
        assertTrue(rows instanceof List);
        List<?> rowsList = (List<?>) rows;
        assertEquals("a\"b", ((List<?>) rowsList.get(0)).get(0));
        assertEquals("line\nnext", ((List<?>) rowsList.get(1)).get(0));
    }

    /**
     * Проверяет, что некорректный JSON отклоняется.
     */
    @Test
    @DisplayName("Некорректный JSON вызывает IllegalArgumentException")
    void rejectsInvalidJson() {
        JsonParser parser = new JsonParser();

        assertThrows(IllegalArgumentException.class, () -> parser.parse("{\"key\":}"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("[1,] extra"));
    }
}

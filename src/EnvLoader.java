import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс для чтения переменных окружения и файла .env.
 */
public class EnvLoader {
    /**
     * Создает загрузчик переменных окружения.
     */
    public EnvLoader() {
    }

    /**
     * Возвращает значение переменной по ключу.
     *
     * @param key имя переменной
     * @return значение или null, если переменная не найдена
     */
    public String get(String key) {
        String value = System.getenv(key);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }

        Map<String, String> fileValues = readDotEnv();
        value = fileValues.get(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    /**
     * Читает значения из файла .env.
     *
     * @return карта переменных из файла
     */
    private Map<String, String> readDotEnv() {
        Map<String, String> values = new HashMap<String, String>();
        Path envPath = Path.of(".env");
        if (!Files.exists(envPath)) {
            return values;
        }

        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int separatorIndex = trimmed.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = trimmed.substring(0, separatorIndex).trim();
                String value = trimmed.substring(separatorIndex + 1).trim();
                values.put(key, stripQuotes(value));
            }
        } catch (IOException exception) {
            System.err.println("Не удалось прочитать .env: " + exception.getMessage());
        }

        return values;
    }

    /**
     * Убирает кавычки вокруг значения.
     *
     * @param value исходное значение
     * @return значение без внешних кавычек
     */
    private String stripQuotes(String value) {
        if (value.length() >= 2) {
            boolean hasDoubleQuotes = value.startsWith("\"") && value.endsWith("\"");
            boolean hasSingleQuotes = value.startsWith("'") && value.endsWith("'");
            if (hasDoubleQuotes || hasSingleQuotes) {
                return value.substring(1, value.length() - 1);
            }
        }

        return value;
    }
}

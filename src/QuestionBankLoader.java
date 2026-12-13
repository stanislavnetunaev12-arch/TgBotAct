import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Класс для загрузки банка загадок из внешнего JSON-файла.
 *
 * <p>Обязательными полями записи являются текст загадки, правильный ответ и категория.
 * Записи с пустыми обязательными полями, некорректным идентификатором или повторяющимся
 * идентификатором пропускаются, а причина пропуска пишется в лог.</p>
 */
public class QuestionBankLoader {
    /**
     * Имя поля с массивом загадок в корневом объекте JSON.
     */
    private static final String QUESTIONS_FIELD = "questions";

    /**
     * Логгер загрузчика.
     */
    private final Logger logger;

    /**
     * Парсер JSON.
     */
    private final JsonParser jsonParser;

    /**
     * Создает загрузчик банка загадок.
     *
     * @param jsonParser парсер JSON
     */
    public QuestionBankLoader(JsonParser jsonParser) {
        this.jsonParser = jsonParser;
        this.logger = Logger.getLogger(QuestionBankLoader.class.getName());
    }

    /**
     * Загружает банк загадок из файла.
     *
     * @param filePath путь к JSON-файлу
     * @return список корректных загадок
     */
    public List<Question> load(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Не задан путь к файлу банка загадок");
        }

        Path path = Path.of(filePath.trim());
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать файл банка загадок: " + path, exception);
        }
    }

    /**
     * Разбирает и проверяет JSON-содержимое банка загадок.
     *
     * @param json JSON-содержимое
     * @return список корректных загадок
     */
    public List<Question> parse(String json) {
        Object root = jsonParser.parse(json);
        if (!(root instanceof Map)) {
            throw new IllegalArgumentException("Корневой элемент банка загадок должен быть JSON-объектом");
        }

        Object rawQuestions = ((Map<?, ?>) root).get(QUESTIONS_FIELD);
        if (!(rawQuestions instanceof List)) {
            throw new IllegalArgumentException("Поле " + QUESTIONS_FIELD + " должно быть JSON-массивом");
        }

        List<?> records = (List<?>) rawQuestions;
        List<Question> questions = new ArrayList<Question>();
        Set<Integer> usedIds = new HashSet<Integer>();
        int nextAutoId = 1;

        for (int index = 0; index < records.size(); index++) {
            Object rawRecord = records.get(index);
            if (!(rawRecord instanceof Map)) {
                logSkipped(index, "ожидался JSON-объект");
                continue;
            }

            Map<?, ?> record = (Map<?, ?>) rawRecord;
            String questionText = readText(record, "question");
            String answer = readText(record, "answer");
            String category = readText(record, "category");
            if (questionText == null || answer == null || category == null) {
                logSkipped(index, "не заполнены обязательные поля question, answer или category");
                continue;
            }

            int questionId;
            if (!record.containsKey("id") || record.get("id") == null) {
                questionId = nextFreeId(nextAutoId, usedIds);
                nextAutoId = questionId + 1;
            } else {
                Integer parsedId = readPositiveId(record.get("id"));
                if (parsedId == null) {
                    logSkipped(index, "идентификатор должен быть положительным целым числом");
                    continue;
                }
                if (usedIds.contains(parsedId)) {
                    logSkipped(index, "идентификатор " + parsedId + " уже используется");
                    continue;
                }
                questionId = parsedId;
            }

            usedIds.add(questionId);
            questions.add(new Question(questionId, questionText, answer, category, readText(record, "hint")));
        }

        logger.info("Загружено загадок из JSON: " + questions.size());
        return questions;
    }

    /**
     * Читает непустую строку из записи.
     *
     * @param record запись загадки
     * @param field имя поля
     * @return строка без пробелов по краям или null
     */
    private String readText(Map<?, ?> record, String field) {
        Object value = record.get(field);
        if (!(value instanceof String)) {
            return null;
        }

        String text = ((String) value).trim();
        if (text.isEmpty()) {
            return null;
        }
        return text;
    }

    /**
     * Читает положительный целочисленный идентификатор.
     *
     * @param value значение поля id
     * @return идентификатор или null, если значение некорректно
     */
    private Integer readPositiveId(Object value) {
        if (!(value instanceof Number)) {
            return null;
        }

        long longValue = ((Number) value).longValue();
        if (longValue <= 0 || longValue > Integer.MAX_VALUE) {
            return null;
        }
        return (int) longValue;
    }

    /**
     * Подбирает свободный идентификатор для записи без id.
     *
     * @param start начальный идентификатор
     * @param usedIds уже занятые идентификаторы
     * @return свободный идентификатор
     */
    private int nextFreeId(int start, Set<Integer> usedIds) {
        int candidate = start;
        while (usedIds.contains(candidate)) {
            candidate++;
        }
        return candidate;
    }

    /**
     * Пишет в лог причину пропуска записи.
     *
     * @param index индекс записи, начиная с нуля
     * @param reason причина пропуска
     */
    private void logSkipped(int index, String reason) {
        logger.warning("Пропущена загадка №" + (index + 1) + ": " + reason);
    }
}

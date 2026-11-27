import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Класс с тестами для основных сценариев бота.
 */
public class SimpleTest {
    /**
     * Создает объект тестового класса.
     */
    public SimpleTest() {
    }

    /**
     * Точка входа для запуска тестов.
     *
     * @param args аргументы командной строки
     * @throws Exception если во время тестов произошла ошибка
     */
    public static void main(String[] args) throws Exception {
        SimpleTest test = new SimpleTest();
        test.runAll();
    }

    /**
     * Запускает все тесты по порядку.
     *
     * @throws Exception если во время тестов произошла ошибка
     */
    public void runAll() throws Exception {
        System.out.println("=== Запуск тестов чат-бота ===\n");

        testQuestionStorage();
        testQuestionCheckAnswer();
        testUserProgress();
        testBotKeyboardFactory();
        testJsonParser();
        testStartAndHelp();
        testQuestionCommand();
        testUserStatistics();
        testRating();
        testSkipButton();
        testIncorrectAnswer();
        testEmptyInput();
        testAllQuestionsCompleted();
        testDatabasePersistence();

        System.out.println("\n=== Все тесты завершены ===");
    }

    /**
     * Проверяет базовую работу хранилища вопросов.
     */
    public void testQuestionStorage() {
        System.out.println("Тест 1: Хранилище вопросов");

        QuestionStorage storage = new QuestionStorage();

        if (storage.getQuestionsCount() > 0) {
            System.out.println("OK В хранилище есть вопросы");
        } else {
            System.out.println("ERROR В хранилище нет вопросов");
            return;
        }

        Question question = storage.getQuestion(0);
        if (question != null && question.getQuestion() != null && question.getAnswer() != null) {
            System.out.println("OK Первый вопрос корректен");
        } else {
            System.out.println("ERROR Первый вопрос некорректен");
        }
    }

    /**
     * Проверяет сравнение ответов.
     */
    public void testQuestionCheckAnswer() {
        System.out.println("\nТест 2: Проверка ответов");

        Question question = new Question("Тестовая загадка", "правильный ответ");

        if (question.checkAnswer("ПРАВИЛЬНЫЙ ОТВЕТ")) {
            System.out.println("OK Регистр игнорируется");
        } else {
            System.out.println("ERROR Регистр не игнорируется");
        }

        if (question.checkAnswer(" правильный ответ ")) {
            System.out.println("OK Пробелы обрезаются");
        } else {
            System.out.println("ERROR Пробелы не обрезаются");
        }
    }

    /**
     * Проверяет подсчет прогресса пользователя.
     */
    public void testUserProgress() {
        System.out.println("\nТест 3: Прогресс пользователя");

        Set<Integer> completed = new HashSet<Integer>();
        UserProgress userProgress = new UserProgress(1L, "Тест", 0, 0, 0, completed);

        userProgress.recordAnswer(true, 0);
        userProgress.recordAnswer(false, 1);
        userProgress.advanceQuestion(5);

        if (userProgress.getCorrectAnswers() == 1 && userProgress.getTotalAnswers() == 2) {
            System.out.println("OK Счетчики ответов считаются");
        } else {
            System.out.println("ERROR Счетчики ответов неверные");
        }

        if (userProgress.getRating() == 50 && userProgress.getCurrentQuestionIndex() == 1) {
            System.out.println("OK Рейтинг и переход к вопросу работают");
        } else {
            System.out.println("ERROR Рейтинг или переход неверные");
        }
    }

    /**
     * Проверяет создание клавиатуры бота.
     */
    public void testBotKeyboardFactory() {
        System.out.println("\nТест 4: Клавиатура бота");

        BotKeyboardFactory factory = new BotKeyboardFactory();
        String keyboardJson = factory.getMainKeyboardJson();

        if (keyboardJson.contains("Статистика") && keyboardJson.contains("Пропустить")) {
            System.out.println("OK Клавиатура содержит нужные кнопки");
        } else {
            System.out.println("ERROR В клавиатуре не хватает кнопок");
        }
    }

    /**
     * Проверяет работу простого JSON-парсера.
     */
    public void testJsonParser() {
        System.out.println("\nТест 5: JSON-парсер");

        JsonParser parser = new JsonParser();
        Object parsed = parser.parse("{\"name\":\"bot\",\"value\":5,\"ok\":true}");

        if (parsed instanceof java.util.Map) {
            java.util.Map<?, ?> map = (java.util.Map<?, ?>) parsed;
            boolean nameOk = "bot".equals(map.get("name"));
            boolean valueOk = map.get("value") instanceof Number && ((Number) map.get("value")).intValue() == 5;
            boolean flagOk = Boolean.TRUE.equals(map.get("ok"));
            if (nameOk && valueOk && flagOk) {
                System.out.println("OK JSON объект разбирается");
            } else {
                System.out.println("ERROR JSON объект разобран неверно");
            }
        } else {
            System.out.println("ERROR Парсер вернул неверный тип");
        }
    }

    /**
     * Проверяет команды запуска и помощи.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testStartAndHelp() throws Exception {
        System.out.println("\nТест 6: Команды start/help");

        DialogLogic dialog = createDialogLogic();
        BotResponse startResponse = dialog.processInput(1L, "Анна", "/start");

        if (startResponse.getText().contains("Анна") && startResponse.getText().contains("Загадка")
                && startResponse.getReplyMarkupJson().contains("Статистика")) {
            System.out.println("OK Команда /start работает и показывает кнопки");
        } else {
            System.out.println("ERROR Команда /start не работает");
        }

        BotResponse helpResponse = dialog.processInput(1L, "Анна", "Помощь");
        if (helpResponse.getText().contains("/stats") && helpResponse.getText().contains("/rating")) {
            System.out.println("OK Команда /help работает");
        } else {
            System.out.println("ERROR Команда /help не работает");
        }
    }

    /**
     * Проверяет команду текущего вопроса.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testQuestionCommand() throws Exception {
        System.out.println("\nТест 7: Команда текущего вопроса");

        DialogLogic dialog = createDialogLogic();
        BotResponse response = dialog.processInput(1L, "Анна", "/question");

        if (response.getText().contains("Загадка 1/5") && response.getText().contains("Что идет без ног?")) {
            System.out.println("OK Текущий вопрос показывается");
        } else {
            System.out.println("ERROR Текущий вопрос не показывается");
        }
    }

    /**
     * Проверяет статистику пользователя.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testUserStatistics() throws Exception {
        System.out.println("\nТест 8: Статистика пользователя");

        DialogLogic dialog = createDialogLogic();
        dialog.processInput(1L, "Анна", "время");
        BotResponse statsResponse = dialog.processInput(1L, "Анна", "/stats");

        if (statsResponse.getText().contains("Правильных ответов: 1")
                && statsResponse.getText().contains("Рейтинг: 100%")) {
            System.out.println("OK Статистика пользователя формируется");
        } else {
            System.out.println("ERROR Статистика пользователя неверна");
        }
    }

    /**
     * Проверяет общий рейтинг.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testRating() throws Exception {
        System.out.println("\nТест 9: Рейтинг пользователей");

        DialogLogic dialog = createDialogLogic();
        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(2L, "Борис", "не знаю");

        BotResponse ratingResponse = dialog.processInput(1L, "Анна", "Рейтинг");
        if (ratingResponse.getText().contains("Анна") && ratingResponse.getText().contains("Борис")) {
            System.out.println("OK Рейтинг формируется");
        } else {
            System.out.println("ERROR Рейтинг не формируется");
        }
    }

    /**
     * Проверяет пропуск вопроса.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testSkipButton() throws Exception {
        System.out.println("\nТест 10: Кнопка пропуска");

        DialogLogic dialog = createDialogLogic();
        BotResponse response = dialog.processInput(1L, "Анна", "Пропустить");
        if (response.getText().contains("Правильный ответ") && response.getText().contains("Загадка 2/5")) {
            System.out.println("OK Пропуск вопроса работает");
        } else {
            System.out.println("ERROR Пропуск вопроса не работает");
        }
    }

    /**
     * Проверяет обработку неправильного ответа.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testIncorrectAnswer() throws Exception {
        System.out.println("\nТест 11: Неправильный ответ");

        DialogLogic dialog = createDialogLogic();
        BotResponse response = dialog.processInput(1L, "Анна", "не знаю");

        if (response.getText().contains("Неправильно! Правильный ответ: время")
                && response.getText().contains("Загадка 2/5")) {
            System.out.println("OK Неправильный ответ обрабатывается");
        } else {
            System.out.println("ERROR Неправильный ответ обработан неверно");
        }
    }

    /**
     * Проверяет обработку пустого ввода.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testEmptyInput() throws Exception {
        System.out.println("\nТест 12: Пустой ввод");

        DialogLogic dialog = createDialogLogic();
        BotResponse response = dialog.processInput(1L, "Анна", "   ");

        if (response.getText().contains("Я не получил сообщение") && response.getText().contains("Загадка 1/5")) {
            System.out.println("OK Пустой ввод обрабатывается");
        } else {
            System.out.println("ERROR Пустой ввод обработан неверно");
        }
    }

    /**
     * Проверяет сообщение после прохождения всех загадок.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testAllQuestionsCompleted() throws Exception {
        System.out.println("\nТест 13: Все загадки пройдены");

        DialogLogic dialog = createDialogLogic();
        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(1L, "Анна", "молчание");
        dialog.processInput(1L, "Анна", "яма");
        dialog.processInput(1L, "Анна", "лампочка");
        BotResponse response = dialog.processInput(1L, "Анна", "ель");

        if (response.getText().contains("Ты ответил на все загадки этого набора!")) {
            System.out.println("OK Сообщение о завершении показывается");
        } else {
            System.out.println("ERROR Сообщение о завершении не показывается");
        }
    }

    /**
     * Проверяет сохранение данных в базе.
     *
     * @throws Exception если тест завершился с ошибкой
     */
    public void testDatabasePersistence() throws Exception {
        System.out.println("\nТест 14: Сохранение в БД");

        Path tempFile = Files.createTempFile("chatbot-persist", ".db");
        DatabaseManager databaseManager = new DatabaseManager(
                new DatabaseConfig(DatabaseDialect.SQLITE, "jdbc:sqlite:" + tempFile.toAbsolutePath(), new Properties())
        );
        databaseManager.initialize();

        QuestionStorage storage = new QuestionStorage();
        UserProgressRepository repository = new JdbcUserProgressRepository(databaseManager);
        BotKeyboardFactory botKeyboardFactory = new BotKeyboardFactory();
        DialogLogic firstDialog = new DialogLogic(storage, repository, botKeyboardFactory);
        firstDialog.processInput(42L, "Игрок", "время");

        DialogLogic secondDialog = new DialogLogic(storage, repository, botKeyboardFactory);
        BotResponse stats = secondDialog.processInput(42L, "Игрок", "/stats");
        if (stats.getText().contains("Правильных ответов: 1")) {
            System.out.println("OK Статистика сохраняется в БД");
        } else {
            System.out.println("ERROR Статистика не сохранилась в БД");
        }

        Files.deleteIfExists(tempFile);
    }

    /**
     * Создает логику диалога для тестов.
     *
     * @return объект логики диалога
     * @throws Exception если подготовка не удалась
     */
    private DialogLogic createDialogLogic() throws Exception {
        Path tempFile = Files.createTempFile("chatbot-test", ".db");
        DatabaseManager databaseManager = new DatabaseManager(
                new DatabaseConfig(DatabaseDialect.SQLITE, "jdbc:sqlite:" + tempFile.toAbsolutePath(), new Properties())
        );
        databaseManager.initialize();
        return new DialogLogic(new QuestionStorage(), new JdbcUserProgressRepository(databaseManager), new BotKeyboardFactory());
    }
}

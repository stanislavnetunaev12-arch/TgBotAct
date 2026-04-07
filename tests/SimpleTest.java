import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SimpleTest {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Запуск тестов чат-бота ===\n");

        testQuestionStorage();
        testQuestionCheckAnswer();
        testStartAndHelp();
        testUserStatistics();
        testRating();
        testSkipButton();
        testDatabasePersistence();

        System.out.println("\n=== Все тесты завершены ===");
    }

    public static void testQuestionStorage() {
        System.out.println("Тест 1: Хранилище вопросов");

        QuestionStorage storage = new QuestionStorage();

        if (storage.getQuestionsCount() > 0) {
            System.out.println("OK В хранилище есть вопросы");
        } else {
            System.out.println("ERROR В хранилище нет вопросов");
            return;
        }

        QuestionStorage.Question question = storage.getQuestion(0);
        if (question != null && question.getQuestion() != null && question.getAnswer() != null) {
            System.out.println("OK Первый вопрос корректен");
        } else {
            System.out.println("ERROR Первый вопрос некорректен");
        }
    }

    public static void testQuestionCheckAnswer() {
        System.out.println("\nТест 2: Проверка ответов");

        QuestionStorage.Question question = new QuestionStorage.Question("Тестовая загадка", "правильный ответ");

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

    public static void testStartAndHelp() throws Exception {
        System.out.println("\nТест 3: Команды start/help");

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

    public static void testUserStatistics() throws Exception {
        System.out.println("\nТест 4: Статистика пользователя");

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

    public static void testRating() throws Exception {
        System.out.println("\nТест 5: Рейтинг пользователей");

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

    public static void testSkipButton() throws Exception {
        System.out.println("\nТест 6: Кнопка пропуска");

        DialogLogic dialog = createDialogLogic();
        BotResponse response = dialog.processInput(1L, "Анна", "Пропустить");
        if (response.getText().contains("Правильный ответ") && response.getText().contains("Загадка 2/5")) {
            System.out.println("OK Пропуск вопроса работает");
        } else {
            System.out.println("ERROR Пропуск вопроса не работает");
        }
    }

    public static void testDatabasePersistence() throws Exception {
        System.out.println("\nТест 7: Сохранение в БД");

        Path tempFile = Files.createTempFile("chatbot-persist", ".db");
        DatabaseManager databaseManager = new DatabaseManager(
                new DatabaseConfig(DatabaseConfig.Dialect.SQLITE, "jdbc:sqlite:" + tempFile.toAbsolutePath(), new Properties())
        );
        databaseManager.initialize();

        QuestionStorage storage = new QuestionStorage();
        UserProgressRepository repository = new JdbcUserProgressRepository(databaseManager);
        DialogLogic firstDialog = new DialogLogic(storage, repository);
        firstDialog.processInput(42L, "Игрок", "время");

        DialogLogic secondDialog = new DialogLogic(storage, repository);
        BotResponse stats = secondDialog.processInput(42L, "Игрок", "/stats");
        if (stats.getText().contains("Правильных ответов: 1")) {
            System.out.println("OK Статистика сохраняется в БД");
        } else {
            System.out.println("ERROR Статистика не сохранилась в БД");
        }

        Files.deleteIfExists(tempFile);
    }

    private static DialogLogic createDialogLogic() throws Exception {
        Path tempFile = Files.createTempFile("chatbot-test", ".db");
        DatabaseManager databaseManager = new DatabaseManager(
                new DatabaseConfig(DatabaseConfig.Dialect.SQLITE, "jdbc:sqlite:" + tempFile.toAbsolutePath(), new Properties())
        );
        databaseManager.initialize();
        return new DialogLogic(new QuestionStorage(), new JdbcUserProgressRepository(databaseManager));
    }
}

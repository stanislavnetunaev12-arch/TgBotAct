import java.util.List;

/**
 * Главный класс для запуска Telegram-бота.
 */
public class Main {
    /**
     * Путь к банку загадок по умолчанию.
     */
    private static final String DEFAULT_QUESTION_BANK_PATH = "questions.json";

    /**
     * Создает объект главного класса.
     */
    public Main() {
    }

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        EnvLoader envLoader = new EnvLoader();
        String botToken = envLoader.get("TELEGRAM_BOT_TOKEN");
        if (botToken == null || botToken.trim().isEmpty()) {
            System.err.println("Не задан TELEGRAM_BOT_TOKEN.");
            System.err.println("Добавь токен в переменную окружения или в файл .env рядом с проектом.");
            return;
        }

        QuestionStorage questionStorage = new Main().createQuestionStorage(envLoader);
        DatabaseConfigFactory databaseConfigFactory = new DatabaseConfigFactory(envLoader);
        DatabaseManager databaseManager = new DatabaseManager(databaseConfigFactory.createFromEnvironment());
        databaseManager.initialize();

        UserProgressRepository userProgressRepository = new JdbcUserProgressRepository(databaseManager);
        BotKeyboardFactory botKeyboardFactory = new BotKeyboardFactory();
        DialogLogic dialogLogic = new DialogLogic(questionStorage, userProgressRepository, botKeyboardFactory);
        TelegramApiClient telegramApiClient = new TelegramApiClient(botToken);

        System.out.println("Telegram-бот запущен. Ожидаю сообщения...");
        telegramApiClient.runPollingLoop(dialogLogic);
    }

    /**
     * Загружает внешний банк загадок и создаёт хранилище.
     *
     * <p>Если файл не найден или содержит ошибки, бот пишет причину в лог и
     * использует встроенный банк загадок, чтобы остаться работоспособным.</p>
     *
     * @param envLoader загрузчик переменных окружения
     * @return хранилище загадок
     */
    private QuestionStorage createQuestionStorage(EnvLoader envLoader) {
        String questionBankPath = envLoader.get("QUESTION_BANK_PATH");
        if (questionBankPath == null || questionBankPath.trim().isEmpty()) {
            questionBankPath = DEFAULT_QUESTION_BANK_PATH;
        }

        try {
            List<Question> questions = new QuestionBankLoader(new JsonParser()).load(questionBankPath);
            if (questions.isEmpty()) {
                throw new IllegalStateException("в файле нет ни одной корректной загадки");
            }
            System.out.println("Загружено загадок из " + questionBankPath + ": " + questions.size());
            return new QuestionStorage(questions);
        } catch (RuntimeException exception) {
            System.err.println("Не удалось загрузить банк загадок из " + questionBankPath
                    + ": " + exception.getMessage());
            System.err.println("Используется встроенный банк загадок.");
            return new QuestionStorage();
        }
    }
}

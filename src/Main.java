/**
 * Главный класс для запуска Telegram-бота.
 */
public class Main {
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

        QuestionStorage questionStorage = new QuestionStorage();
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
}

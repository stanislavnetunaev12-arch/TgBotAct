public class Main {
    public static void main(String[] args) {
        String botToken = EnvLoader.get("TELEGRAM_BOT_TOKEN");
        if (botToken == null || botToken.trim().isEmpty()) {
            System.err.println("Не задан TELEGRAM_BOT_TOKEN.");
            System.err.println("Добавь токен в переменную окружения или в файл .env рядом с проектом.");
            return;
        }

        QuestionStorage questionStorage = new QuestionStorage();
        DatabaseManager databaseManager = new DatabaseManager(DatabaseConfig.fromEnvironment());
        databaseManager.initialize();

        UserProgressRepository userProgressRepository = new JdbcUserProgressRepository(databaseManager);
        DialogLogic dialogLogic = new DialogLogic(questionStorage, userProgressRepository);
        TelegramApiClient telegramApiClient = new TelegramApiClient(botToken);

        System.out.println("Telegram-бот запущен. Ожидаю сообщения...");
        telegramApiClient.runPollingLoop(dialogLogic);
    }
}

public class BotKeyboardFactory {
    private static final String MAIN_KEYBOARD_JSON =
            "{\"keyboard\":[" +
                    "[{\"text\":\"Текущий вопрос\"},{\"text\":\"Пропустить\"}]," +
                    "[{\"text\":\"Статистика\"},{\"text\":\"Рейтинг\"}]," +
                    "[{\"text\":\"Помощь\"}]" +
                    "]," +
                    "\"resize_keyboard\":true," +
                    "\"is_persistent\":true}";

    private BotKeyboardFactory() {
    }

    public static String mainKeyboardJson() {
        return MAIN_KEYBOARD_JSON;
    }
}

/**
 * Класс для создания клавиатуры бота.
 */
public class BotKeyboardFactory {
    /**
     * JSON основной клавиатуры.
     */
    private final String mainKeyboardJson;

    /**
     * Создает фабрику клавиатур.
     */
    public BotKeyboardFactory() {
        this.mainKeyboardJson =
                "{\"keyboard\":[" +
                        "[{\"text\":\"Текущий вопрос\"},{\"text\":\"Подсказка\"}]," +
                        "[{\"text\":\"Пропустить\"},{\"text\":\"Статистика\"}]," +
                        "[{\"text\":\"Рейтинг\"},{\"text\":\"Помощь\"}]" +
                        "]," +
                        "\"resize_keyboard\":true," +
                        "\"is_persistent\":true}";
    }

    /**
     * Возвращает JSON основной клавиатуры.
     *
     * @return JSON клавиатуры
     */
    public String getMainKeyboardJson() {
        return mainKeyboardJson;
    }
}

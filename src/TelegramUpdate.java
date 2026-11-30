/**
 * Класс для хранения данных одного обновления из Telegram.
 */
public class TelegramUpdate {
    /**
     * Идентификатор обновления.
     */
    private final long updateId;

    /**
     * Идентификатор чата.
     */
    private final long chatId;

    /**
     * Имя пользователя для отображения.
     */
    private final String displayName;

    /**
     * Текст сообщения.
     */
    private final String text;

    /**
     * Создает объект обновления Telegram.
     *
     * @param updateId идентификатор обновления
     * @param chatId идентификатор чата
     * @param displayName имя пользователя
     * @param text текст сообщения
     */
    public TelegramUpdate(long updateId, long chatId, String displayName, String text) {
        this.updateId = updateId;
        this.chatId = chatId;
        this.displayName = displayName;
        this.text = text;
    }

    /**
     * Возвращает идентификатор обновления.
     *
     * @return идентификатор обновления
     */
    public long getUpdateId() {
        return updateId;
    }

    /**
     * Возвращает идентификатор чата.
     *
     * @return идентификатор чата
     */
    public long getChatId() {
        return chatId;
    }

    /**
     * Возвращает имя пользователя.
     *
     * @return имя пользователя
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Возвращает текст сообщения.
     *
     * @return текст сообщения
     */
    public String getText() {
        return text;
    }
}

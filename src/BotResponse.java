/**
 * Класс для ответа бота пользователю.
 */
public class BotResponse {
    /**
     * Текст ответа.
     */
    private final String text;

    /**
     * JSON с клавиатурой для Telegram.
     */
    private final String replyMarkupJson;

    /**
     * Создает ответ бота.
     *
     * @param text текст ответа
     * @param replyMarkupJson JSON клавиатуры
     */
    public BotResponse(String text, String replyMarkupJson) {
        this.text = text;
        this.replyMarkupJson = replyMarkupJson;
    }

    /**
     * Возвращает текст ответа.
     *
     * @return текст ответа
     */
    public String getText() {
        return text;
    }

    /**
     * Возвращает JSON клавиатуры.
     *
     * @return JSON клавиатуры
     */
    public String getReplyMarkupJson() {
        return replyMarkupJson;
    }
}

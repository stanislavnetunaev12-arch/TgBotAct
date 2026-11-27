import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Класс для работы с Telegram Bot API.
 */
public class TelegramApiClient {
    /**
     * Базовый URL Telegram API.
     */
    private final String baseUrl;

    /**
     * HTTP-клиент для отправки запросов.
     */
    private final HttpClient httpClient;

    /**
     * Парсер JSON-ответов.
     */
    private final JsonParser jsonParser;

    /**
     * Создает клиент Telegram API.
     *
     * @param botToken токен бота
     */
    public TelegramApiClient(String botToken) {
        this.baseUrl = "https://api.telegram.org/bot" + botToken;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.jsonParser = new JsonParser();
    }

    /**
     * Запускает цикл получения обновлений от Telegram.
     *
     * @param dialogLogic логика обработки сообщений
     */
    public void runPollingLoop(DialogLogic dialogLogic) {
        long offset = 0L;

        while (true) {
            try {
                List<TelegramUpdate> updates = getUpdates(offset, 30);
                for (TelegramUpdate update : updates) {
                    offset = update.getUpdateId() + 1;
                    if (update.getText() == null || update.getText().isEmpty()) {
                        continue;
                    }

                    BotResponse response = dialogLogic.processInput(update.getChatId(), update.getDisplayName(), update.getText());
                    sendMessage(update.getChatId(), response);
                }
            } catch (Exception exception) {
                System.err.println("Ошибка при обработке Telegram updates: " + exception.getMessage());
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    /**
     * Получает обновления от Telegram.
     *
     * @param offset смещение обновлений
     * @param timeoutSeconds таймаут long polling
     * @return список обновлений
     * @throws IOException если запрос не удался
     * @throws InterruptedException если поток прерван
     */
    public List<TelegramUpdate> getUpdates(long offset, int timeoutSeconds) throws IOException, InterruptedException {
        String url = baseUrl + "/getUpdates?offset=" + offset + "&timeout=" + timeoutSeconds;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds + 5L))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        Object parsed = jsonParser.parse(response.body());
        if (!(parsed instanceof Map)) {
            return List.of();
        }

        Map<?, ?> root = (Map<?, ?>) parsed;
        Object result = root.get("result");
        if (!(result instanceof List)) {
            return List.of();
        }

        List<?> resultList = (List<?>) result;
        List<TelegramUpdate> updates = new ArrayList<TelegramUpdate>();
        for (Object item : resultList) {
            if (!(item instanceof Map)) {
                continue;
            }

            TelegramUpdate update = parseUpdate((Map<?, ?>) item);
            if (update != null) {
                updates.add(update);
            }
        }

        return updates;
    }

    /**
     * Отправляет сообщение пользователю.
     *
     * @param chatId идентификатор чата
     * @param response ответ бота
     * @throws IOException если запрос не удался
     * @throws InterruptedException если поток прерван
     */
    public void sendMessage(long chatId, BotResponse response) throws IOException, InterruptedException {
        StringBuilder body = new StringBuilder();
        body.append("chat_id=").append(encode(String.valueOf(chatId)));
        body.append("&text=").append(encode(response.getText()));
        if (response.getReplyMarkupJson() != null && !response.getReplyMarkupJson().isEmpty()) {
            body.append("&reply_markup=").append(encode(response.getReplyMarkupJson()));
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/sendMessage"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        httpClient.send(request, HttpResponse.BodyHandlers.discarding());
    }

    /**
     * Преобразует сырые данные в объект обновления.
     *
     * @param rawUpdate сырые данные обновления
     * @return объект обновления или null
     */
    private TelegramUpdate parseUpdate(Map<?, ?> rawUpdate) {
        Object updateIdValue = rawUpdate.get("update_id");
        Object messageValue = rawUpdate.get("message");
        if (!(updateIdValue instanceof Number) || !(messageValue instanceof Map)) {
            return null;
        }

        Map<?, ?> message = (Map<?, ?>) messageValue;
        Object textValue = message.get("text");
        Object chatValue = message.get("chat");
        Object fromValue = message.get("from");
        if (!(textValue instanceof String) || !(chatValue instanceof Map)) {
            return null;
        }

        Map<?, ?> chat = (Map<?, ?>) chatValue;
        Object chatIdValue = chat.get("id");
        if (!(chatIdValue instanceof Number)) {
            return null;
        }

        String displayName = extractDisplayName(fromValue, chat);
        return new TelegramUpdate(
                ((Number) updateIdValue).longValue(),
                ((Number) chatIdValue).longValue(),
                displayName,
                (String) textValue
        );
    }

    /**
     * Получает имя пользователя для отображения.
     *
     * @param fromValue данные отправителя
     * @param chat данные чата
     * @return имя пользователя
     */
    private String extractDisplayName(Object fromValue, Map<?, ?> chat) {
        if (fromValue instanceof Map) {
            Map<?, ?> from = (Map<?, ?>) fromValue;
            String username = asString(from.get("username"));
            if (username != null && !username.isEmpty()) {
                return "@" + username;
            }

            String firstName = asString(from.get("first_name"));
            String lastName = asString(from.get("last_name"));
            String combinedName = ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
            if (!combinedName.isEmpty()) {
                return combinedName;
            }
        }

        String title = asString(chat.get("title"));
        if (title != null && !title.isEmpty()) {
            return title;
        }

        return "Пользователь";
    }

    /**
     * Преобразует объект в строку.
     *
     * @param value исходное значение
     * @return строка или null
     */
    private String asString(Object value) {
        return value instanceof String ? (String) value : null;
    }

    /**
     * Кодирует строку для URL-параметра.
     *
     * @param value исходная строка
     * @return закодированная строка
     */
    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

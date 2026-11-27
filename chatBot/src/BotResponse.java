public class BotResponse {
    private final String text;
    private final String replyMarkupJson;

    public BotResponse(String text, String replyMarkupJson) {
        this.text = text;
        this.replyMarkupJson = replyMarkupJson;
    }

    public String getText() {
        return text;
    }

    public String getReplyMarkupJson() {
        return replyMarkupJson;
    }
}

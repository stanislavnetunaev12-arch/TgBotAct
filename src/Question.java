/**
 * Класс для хранения одной загадки и проверки ответа.
 */
public class Question {
    /**
     * Текст загадки.
     */
    private final String question;

    /**
     * Правильный ответ на загадку.
     */
    private final String answer;

    /**
     * Создает загадку с текстом и ответом.
     *
     * @param question текст загадки
     * @param answer правильный ответ
     */
    public Question(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    /**
     * Возвращает текст загадки.
     *
     * @return текст загадки
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Возвращает правильный ответ.
     *
     * @return правильный ответ
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * Проверяет ответ пользователя без учета регистра и лишних пробелов.
     *
     * @param userAnswer ответ пользователя
     * @return true, если ответ правильный
     */
    public boolean checkAnswer(String userAnswer) {
        return userAnswer != null && answer.equalsIgnoreCase(userAnswer.trim());
    }
}

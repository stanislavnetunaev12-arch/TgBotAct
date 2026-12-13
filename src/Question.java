/**
 * Класс для хранения одной загадки, её подсказок и проверки ответа.
 */
public class Question {
    /**
     * Категория загадки по умолчанию.
     */
    private static final String DEFAULT_CATEGORY = "Логика";

    /**
     * Идентификатор загадки.
     */
    private final int id;

    /**
     * Текст загадки.
     */
    private final String question;

    /**
     * Правильный ответ на загадку.
     */
    private final String answer;

    /**
     * Тематическая категория загадки.
     */
    private final String category;

    /**
     * Смысловая подсказка к загадке.
     */
    private final String hint;

    /**
     * Создает загадку с идентификатором, категорией и подсказкой.
     *
     * @param id идентификатор загадки
     * @param question текст загадки
     * @param answer правильный ответ
     * @param category тематическая категория
     * @param hint смысловая подсказка
     */
    public Question(int id, String question, String answer, String category, String hint) {
        this.id = id;
        this.question = question;
        this.answer = answer;
        this.category = isBlank(category) ? DEFAULT_CATEGORY : category.trim();
        this.hint = isBlank(hint) ? null : hint.trim();
    }

    /**
     * Создает загадку без категории и подсказки.
     *
     * @param question текст загадки
     * @param answer правильный ответ
     */
    public Question(String question, String answer) {
        this(0, question, answer, DEFAULT_CATEGORY, null);
    }

    /**
     * Создает загадку с идентификатором без подсказки.
     *
     * @param id идентификатор загадки
     * @param question текст загадки
     * @param answer правильный ответ
     */
    public Question(int id, String question, String answer) {
        this(id, question, answer, DEFAULT_CATEGORY, null);
    }

    /**
     * Возвращает идентификатор загадки.
     *
     * @return идентификатор загадки
     */
    public int getId() {
        return id;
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
     * Возвращает тематическую категорию загадки.
     *
     * @return категория загадки
     */
    public String getCategory() {
        return category;
    }

    /**
     * Возвращает смысловую подсказку к загадке.
     *
     * @return первая подсказка
     */
    public String getHint() {
        return hint;
    }

    /**
     * Возвращает первую подсказку или общий совет, если авторская подсказка не задана.
     *
     * @return текст первой подсказки
     */
    public String getFirstHint() {
        if (hint == null) {
            return "Подумай о смысле загадки и попробуй ответить ещё раз.";
        }
        return hint;
    }

    /**
     * Возвращает вторую подсказку с маской слова.
     *
     * @return текст второй подсказки
     */
    public String getSecondHint() {
        return "Слово из " + getAnswerLength() + " букв: " + getAnswerMask();
    }

    /**
     * Возвращает длину правильного ответа без пробелов по краям.
     *
     * @return длина ответа
     */
    public int getAnswerLength() {
        return answer.trim().length();
    }

    /**
     * Возвращает маску ответа, в которой открыты первая и последняя буквы.
     *
     * @return маска слова
     */
    public String getAnswerMask() {
        String normalizedAnswer = answer.trim();
        if (normalizedAnswer.length() <= 2) {
            return normalizedAnswer;
        }

        StringBuilder mask = new StringBuilder();
        mask.append(normalizedAnswer.charAt(0));
        for (int index = 1; index < normalizedAnswer.length() - 1; index++) {
            mask.append('*');
        }
        mask.append(normalizedAnswer.charAt(normalizedAnswer.length() - 1));
        return mask.toString();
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

    /**
     * Проверяет, пустая ли строка.
     *
     * @param value проверяемая строка
     * @return true, если строка пустая
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

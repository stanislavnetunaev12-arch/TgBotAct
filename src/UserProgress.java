import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Класс для хранения прогресса пользователя.
 */
public class UserProgress {
    /**
     * Идентификатор пользователя.
     */
    private final long userId;

    /**
     * Набор индексов пройденных вопросов.
     */
    private final Set<Integer> completedQuestions;

    /**
     * Имя пользователя.
     */
    private String displayName;

    /**
     * Индекс текущего вопроса.
     */
    private int currentQuestionIndex;

    /**
     * Количество правильных ответов.
     */
    private int correctAnswers;

    /**
     * Общее количество ответов.
     */
    private int totalAnswers;

    /**
     * Создает новый прогресс пользователя.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     */
    public UserProgress(long userId, String displayName) {
        this(userId, displayName, 0, 0, 0, new HashSet<Integer>());
    }

    /**
     * Создает прогресс пользователя с заданными значениями.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @param currentQuestionIndex индекс текущего вопроса
     * @param correctAnswers количество правильных ответов
     * @param totalAnswers общее количество ответов
     * @param completedQuestions набор пройденных вопросов
     */
    public UserProgress(long userId, String displayName, int currentQuestionIndex, int correctAnswers, int totalAnswers,
                        Set<Integer> completedQuestions) {
        this.userId = userId;
        this.displayName = getSafeDisplayName(displayName);
        this.currentQuestionIndex = currentQuestionIndex;
        this.correctAnswers = correctAnswers;
        this.totalAnswers = totalAnswers;
        this.completedQuestions = new HashSet<Integer>(completedQuestions);
    }

    /**
     * Возвращает идентификатор пользователя.
     *
     * @return идентификатор пользователя
     */
    public long getUserId() {
        return userId;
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
     * Обновляет имя пользователя, если оно не пустое.
     *
     * @param displayName новое имя пользователя
     */
    public void updateDisplayName(String displayName) {
        if (displayName != null && !displayName.trim().isEmpty()) {
            this.displayName = displayName.trim();
        }
    }

    /**
     * Возвращает индекс текущего вопроса.
     *
     * @return индекс текущего вопроса
     */
    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    /**
     * Переключает пользователя на следующий вопрос.
     *
     * @param questionsCount общее количество вопросов
     */
    public void advanceQuestion(int questionsCount) {
        currentQuestionIndex++;
        if (currentQuestionIndex >= questionsCount) {
            currentQuestionIndex = 0;
        }
    }

    /**
     * Записывает результат ответа пользователя.
     *
     * @param isCorrect был ли ответ правильным
     * @param questionIndex индекс вопроса
     */
    public void recordAnswer(boolean isCorrect, int questionIndex) {
        totalAnswers++;
        completedQuestions.add(questionIndex);
        if (isCorrect) {
            correctAnswers++;
        }
    }

    /**
     * Возвращает количество правильных ответов.
     *
     * @return количество правильных ответов
     */
    public int getCorrectAnswers() {
        return correctAnswers;
    }

    /**
     * Возвращает количество уникальных пройденных вопросов.
     *
     * @return количество пройденных вопросов
     */
    public int getCompletedQuestionsCount() {
        return completedQuestions.size();
    }

    /**
     * Возвращает общее количество ответов.
     *
     * @return общее количество ответов
     */
    public int getTotalAnswers() {
        return totalAnswers;
    }

    /**
     * Возвращает рейтинг пользователя в процентах.
     *
     * @return рейтинг в процентах
     */
    public int getRating() {
        if (totalAnswers == 0) {
            return 0;
        }
        return (correctAnswers * 100) / totalAnswers;
    }

    /**
     * Возвращает набор индексов пройденных вопросов.
     *
     * @return набор индексов пройденных вопросов
     */
    public Set<Integer> getCompletedQuestionIndexes() {
        return Collections.unmodifiableSet(completedQuestions);
    }

    /**
     * Возвращает безопасное имя пользователя.
     *
     * @param displayName исходное имя
     * @return имя для сохранения
     */
    private String getSafeDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return "Игрок";
        }
        return displayName.trim();
    }
}

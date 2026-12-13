/**
 * Класс с итогами прохождения теста по одной категории.
 */
public class CategoryProgress {
    /**
     * Название категории.
     */
    private final String category;

    /**
     * Количество полностью пройденных тестов.
     */
    private int completedTests;

    /**
     * Количество правильных ответов в последнем тесте.
     */
    private int lastCorrectAnswers;

    /**
     * Количество вопросов в последнем тесте.
     */
    private int lastTotalQuestions;

    /**
     * Сумма баллов, набранных за тесты этой категории.
     */
    private int totalPoints;

    /**
     * Создает пустой прогресс по категории.
     *
     * @param category название категории
     */
    public CategoryProgress(String category) {
        this(category, 0, 0, 0, 0);
    }

    /**
     * Создает прогресс по категории с заданными значениями.
     *
     * @param category название категории
     * @param completedTests количество пройденных тестов
     * @param lastCorrectAnswers правильных ответов в последнем тесте
     * @param lastTotalQuestions вопросов в последнем тесте
     * @param totalPoints сумма баллов за тесты категории
     */
    public CategoryProgress(String category, int completedTests, int lastCorrectAnswers,
                            int lastTotalQuestions, int totalPoints) {
        this.category = category;
        this.completedTests = completedTests;
        this.lastCorrectAnswers = lastCorrectAnswers;
        this.lastTotalQuestions = lastTotalQuestions;
        this.totalPoints = totalPoints;
    }

    /**
     * Возвращает название категории.
     *
     * @return название категории
     */
    public String getCategory() {
        return category;
    }

    /**
     * Возвращает количество пройденных тестов.
     *
     * @return количество пройденных тестов
     */
    public int getCompletedTests() {
        return completedTests;
    }

    /**
     * Возвращает число правильных ответов в последнем тесте.
     *
     * @return число правильных ответов
     */
    public int getLastCorrectAnswers() {
        return lastCorrectAnswers;
    }

    /**
     * Возвращает число вопросов в последнем тесте.
     *
     * @return число вопросов
     */
    public int getLastTotalQuestions() {
        return lastTotalQuestions;
    }

    /**
     * Возвращает сумму баллов за тесты категории.
     *
     * @return сумма баллов
     */
    public int getTotalPoints() {
        return totalPoints;
    }

    /**
     * Записывает результат очередного завершенного теста.
     *
     * @param correctAnswers число правильных ответов
     * @param totalQuestions число вопросов
     * @param points набранные баллы
     */
    public void recordResult(int correctAnswers, int totalQuestions, int points) {
        completedTests++;
        lastCorrectAnswers = correctAnswers;
        lastTotalQuestions = totalQuestions;
        totalPoints += points;
    }
}

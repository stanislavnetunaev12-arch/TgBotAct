import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Класс для хранения прогресса пользователя, текущего теста и набранных баллов.
 */
public class UserProgress {
    /**
     * Категория теста по умолчанию.
     */
    public static final String DEFAULT_CATEGORY = "Случайный микс";

    /**
     * Максимальное количество подсказок на один вопрос.
     */
    public static final int MAX_HINTS = 2;

    /**
     * Баллы за ответ без подсказок.
     */
    private static final int POINTS_WITHOUT_HINTS = 100;

    /**
     * Баллы за ответ с одной подсказкой.
     */
    private static final int POINTS_WITH_ONE_HINT = 70;

    /**
     * Баллы за ответ с двумя подсказками.
     */
    private static final int POINTS_WITH_TWO_HINTS = 40;

    /**
     * Идентификатор пользователя.
     */
    private final long userId;

    /**
     * Набор идентификаторов пройденных вопросов.
     */
    private final Set<Integer> completedQuestions;

    /**
     * Итоги тестов по категориям.
     */
    private final Map<String, CategoryProgress> categoryResults;

    /**
     * Имя пользователя.
     */
    private String displayName;

    /**
     * Сумма набранных баллов.
     */
    private int totalPoints;

    /**
     * Количество правильных ответов.
     */
    private int correctAnswers;

    /**
     * Общее количество ответов.
     */
    private int totalAnswers;

    /**
     * Выбранная пользователем категория.
     */
    private String selectedCategory;

    /**
     * Категория текущего теста.
     */
    private String sessionCategory;

    /**
     * Идентификаторы вопросов текущего теста в порядке прохождения.
     */
    private List<Integer> sessionQuestionIds;

    /**
     * Позиция текущего вопроса в тесте.
     */
    private int sessionPosition;

    /**
     * Количество правильных ответов в текущем тесте.
     */
    private int sessionCorrectAnswers;

    /**
     * Количество баллов, набранных в текущем тесте.
     */
    private int sessionPoints;

    /**
     * Признак завершения текущего теста.
     */
    private boolean sessionFinished;

    /**
     * Количество использованных подсказок на текущем вопросе.
     */
    private int hintsUsed;

    /**
     * Количество ошибок подряд на текущем вопросе.
     */
    private int consecutiveErrors;

    /**
     * Создает новый прогресс пользователя.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     */
    public UserProgress(long userId, String displayName) {
        this(userId, displayName, 0, 0, 0, new HashSet<Integer>(), DEFAULT_CATEGORY,
                "", new ArrayList<Integer>(), 0, 0, 0, false, 0, 0,
                new LinkedHashMap<String, CategoryProgress>());
    }

    /**
     * Создает прогресс пользователя со всеми сохраненными значениями.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @param totalPoints сумма набранных баллов
     * @param correctAnswers количество правильных ответов
     * @param totalAnswers общее количество ответов
     * @param completedQuestions набор пройденных вопросов
     * @param selectedCategory выбранная категория
     * @param sessionCategory категория текущего теста
     * @param sessionQuestionIds вопросы текущего теста
     * @param sessionPosition позиция текущего вопроса
     * @param sessionCorrectAnswers правильные ответы в текущем тесте
     * @param sessionPoints баллы текущего теста
     * @param sessionFinished признак завершения теста
     * @param hintsUsed использованные подсказки
     * @param consecutiveErrors ошибки подряд
     * @param categoryResults итоги тестов по категориям
     */
    public UserProgress(long userId, String displayName, int totalPoints, int correctAnswers, int totalAnswers,
                        Set<Integer> completedQuestions, String selectedCategory, String sessionCategory,
                        List<Integer> sessionQuestionIds, int sessionPosition, int sessionCorrectAnswers,
                        int sessionPoints, boolean sessionFinished, int hintsUsed, int consecutiveErrors,
                        Map<String, CategoryProgress> categoryResults) {
        this.userId = userId;
        this.displayName = getSafeDisplayName(displayName);
        this.totalPoints = Math.max(0, totalPoints);
        this.correctAnswers = Math.max(0, correctAnswers);
        this.totalAnswers = Math.max(0, totalAnswers);
        this.completedQuestions = new HashSet<Integer>(completedQuestions);
        this.selectedCategory = getSafeCategory(selectedCategory);
        this.sessionCategory = sessionCategory == null ? "" : sessionCategory.trim();
        this.sessionQuestionIds = new ArrayList<Integer>(sessionQuestionIds);
        this.sessionPosition = Math.max(0, Math.min(sessionPosition, this.sessionQuestionIds.size()));
        this.sessionCorrectAnswers = Math.max(0, sessionCorrectAnswers);
        this.sessionPoints = Math.max(0, sessionPoints);
        this.sessionFinished = sessionFinished;
        this.hintsUsed = Math.max(0, Math.min(MAX_HINTS, hintsUsed));
        this.consecutiveErrors = Math.max(0, consecutiveErrors);
        this.categoryResults = new LinkedHashMap<String, CategoryProgress>(categoryResults);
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
     * Возвращает сумму набранных баллов.
     *
     * @return сумма баллов
     */
    public int getTotalPoints() {
        return totalPoints;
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
     * Возвращает набор идентификаторов пройденных вопросов.
     *
     * @return набор идентификаторов вопросов
     */
    public Set<Integer> getCompletedQuestionIndexes() {
        return Collections.unmodifiableSet(completedQuestions);
    }

    /**
     * Возвращает выбранную пользователем категорию.
     *
     * @return выбранная категория
     */
    public String getSelectedCategory() {
        return selectedCategory;
    }

    /**
     * Сохраняет выбранную пользователем категорию.
     *
     * @param category название категории
     */
    public void selectCategory(String category) {
        this.selectedCategory = getSafeCategory(category);
    }

    /**
     * Запускает новый тест по указанной категории.
     *
     * @param category категория теста
     * @param questionIds идентификаторы вопросов в порядке прохождения
     */
    public void startTest(String category, List<Integer> questionIds) {
        this.selectedCategory = getSafeCategory(category);
        this.sessionCategory = selectedCategory;
        this.sessionQuestionIds = new ArrayList<Integer>(questionIds);
        this.sessionPosition = 0;
        this.sessionCorrectAnswers = 0;
        this.sessionPoints = 0;
        this.sessionFinished = sessionQuestionIds.isEmpty();
        this.hintsUsed = 0;
        this.consecutiveErrors = 0;
    }

    /**
     * Проверяет, есть ли в профиле сохраненный тест.
     *
     * @return true, если тест был запущен
     */
    public boolean hasSession() {
        return !sessionQuestionIds.isEmpty();
    }

    /**
     * Возвращает категорию текущего теста.
     *
     * @return категория теста
     */
    public String getSessionCategory() {
        return sessionCategory;
    }

    /**
     * Возвращает вопросы текущего теста.
     *
     * @return список идентификаторов вопросов
     */
    public List<Integer> getSessionQuestionIds() {
        return Collections.unmodifiableList(sessionQuestionIds);
    }

    /**
     * Возвращает позицию текущего вопроса.
     *
     * @return позиция текущего вопроса, начиная с нуля
     */
    public int getSessionPosition() {
        return sessionPosition;
    }

    /**
     * Возвращает количество вопросов в текущем тесте.
     *
     * @return количество вопросов
     */
    public int getSessionSize() {
        return sessionQuestionIds.size();
    }

    /**
     * Возвращает количество правильных ответов в текущем тесте.
     *
     * @return правильные ответы текущего теста
     */
    public int getSessionCorrectAnswers() {
        return sessionCorrectAnswers;
    }

    /**
     * Возвращает количество баллов, набранных в текущем тесте.
     *
     * @return баллы текущего теста
     */
    public int getSessionPoints() {
        return sessionPoints;
    }

    /**
     * Проверяет, завершен ли текущий тест.
     *
     * @return true, если тест завершен
     */
    public boolean isSessionFinished() {
        return sessionFinished;
    }

    /**
     * Возвращает идентификатор текущего вопроса.
     *
     * @return идентификатор вопроса или -1, если вопроса нет
     */
    public int getCurrentQuestionId() {
        if (sessionFinished || sessionPosition < 0 || sessionPosition >= sessionQuestionIds.size()) {
            return -1;
        }
        return sessionQuestionIds.get(sessionPosition);
    }

    /**
     * Возвращает количество использованных подсказок на текущем вопросе.
     *
     * @return количество подсказок
     */
    public int getHintsUsed() {
        return hintsUsed;
    }

    /**
     * Открывает следующую подсказку.
     *
     * @return количество открытых подсказок после вызова
     */
    public int requestHint() {
        if (hintsUsed < MAX_HINTS) {
            hintsUsed++;
        }
        return hintsUsed;
    }

    /**
     * Возвращает количество ошибок подряд на текущем вопросе.
     *
     * @return количество ошибок подряд
     */
    public int getConsecutiveErrors() {
        return consecutiveErrors;
    }

    /**
     * Возвращает количество баллов за правильный ответ с учетом подсказок.
     *
     * @return количество баллов
     */
    public int getPointsForCurrentQuestion() {
        if (hintsUsed >= MAX_HINTS) {
            return POINTS_WITH_TWO_HINTS;
        }
        if (hintsUsed == 1) {
            return POINTS_WITH_ONE_HINT;
        }
        return POINTS_WITHOUT_HINTS;
    }

    /**
     * Записывает правильный ответ и начисляет баллы.
     *
     * @param questionId идентификатор вопроса
     * @param points количество начисленных баллов
     */
    public void recordCorrectAnswer(int questionId, int points) {
        int safePoints = Math.max(0, points);
        totalAnswers++;
        correctAnswers++;
        totalPoints += safePoints;
        sessionCorrectAnswers++;
        sessionPoints += safePoints;
        completedQuestions.add(questionId);
    }

    /**
     * Записывает неправильный ответ.
     *
     * @param questionId идентификатор вопроса
     */
    public void recordWrongAnswer(int questionId) {
        totalAnswers++;
        consecutiveErrors++;
        completedQuestions.add(questionId);
    }

    /**
     * Записывает пропуск вопроса.
     *
     * @param questionId идентификатор вопроса
     */
    public void recordSkip(int questionId) {
        totalAnswers++;
        completedQuestions.add(questionId);
    }

    /**
     * Переходит к следующему вопросу теста и сбрасывает счетчики подсказок и ошибок.
     *
     * @return true, если тест завершен
     */
    public boolean advanceSession() {
        if (sessionFinished) {
            return true;
        }

        sessionPosition++;
        hintsUsed = 0;
        consecutiveErrors = 0;
        if (sessionPosition >= sessionQuestionIds.size()) {
            sessionFinished = true;
            recordSessionResult();
        }
        return sessionFinished;
    }

    /**
     * Возвращает итоги тестов по категориям.
     *
     * @return карта итогов по категориям
     */
    public Map<String, CategoryProgress> getCategoryResults() {
        return Collections.unmodifiableMap(categoryResults);
    }

    /**
     * Возвращает итоги по конкретной категории.
     *
     * @param category название категории
     * @return прогресс по категории или null
     */
    public CategoryProgress getCategoryProgress(String category) {
        return categoryResults.get(category);
    }

    /**
     * Сохраняет результат завершенного теста в статистике категории.
     */
    private void recordSessionResult() {
        if (sessionCategory.isEmpty() || sessionQuestionIds.isEmpty()) {
            return;
        }

        CategoryProgress progress = categoryResults.get(sessionCategory);
        if (progress == null) {
            progress = new CategoryProgress(sessionCategory);
            categoryResults.put(sessionCategory, progress);
        }
        progress.recordResult(sessionCorrectAnswers, sessionQuestionIds.size(), sessionPoints);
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

    /**
     * Возвращает безопасное название категории.
     *
     * @param category исходная категория
     * @return категория для сохранения
     */
    private String getSafeCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return DEFAULT_CATEGORY;
        }
        return category.trim();
    }
}

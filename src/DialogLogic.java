import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Класс с основной логикой диалога бота.
 */
public class DialogLogic {
    /**
     * Команда запуска бота.
     */
    private static final String COMMAND_START = "/start";

    /**
     * Команда помощи.
     */
    private static final String COMMAND_HELP = "/help";

    /**
     * Команда статистики.
     */
    private static final String COMMAND_STATS = "/stats";

    /**
     * Команда рейтинга.
     */
    private static final String COMMAND_RATING = "/rating";

    /**
     * Команда текущего вопроса.
     */
    private static final String COMMAND_QUESTION = "/question";

    /**
     * Команда пропуска вопроса.
     */
    private static final String COMMAND_SKIP = "/skip";

    /**
     * Текст кнопки помощи.
     */
    private static final String BUTTON_HELP = "Помощь";

    /**
     * Текст кнопки статистики.
     */
    private static final String BUTTON_STATS = "Статистика";

    /**
     * Текст кнопки рейтинга.
     */
    private static final String BUTTON_RATING = "Рейтинг";

    /**
     * Текст кнопки текущего вопроса.
     */
    private static final String BUTTON_QUESTION = "Текущий вопрос";

    /**
     * Текст кнопки пропуска.
     */
    private static final String BUTTON_SKIP = "Пропустить";

    /**
     * Хранилище загадок.
     */
    private final QuestionStorage questionStorage;

    /**
     * Репозиторий прогресса пользователей.
     */
    private final UserProgressRepository userProgressRepository;

    /**
     * Фабрика клавиатур бота.
     */
    private final BotKeyboardFactory botKeyboardFactory;

    /**
     * Создает объект логики диалога.
     *
     * @param questionStorage хранилище загадок
     * @param userProgressRepository репозиторий прогресса
     * @param botKeyboardFactory фабрика клавиатур
     */
    public DialogLogic(QuestionStorage questionStorage, UserProgressRepository userProgressRepository,
                       BotKeyboardFactory botKeyboardFactory) {
        this.questionStorage = questionStorage;
        this.userProgressRepository = userProgressRepository;
        this.botKeyboardFactory = botKeyboardFactory;
    }

    /**
     * Обрабатывает сообщение пользователя и возвращает ответ бота.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @param userInput текст сообщения
     * @return ответ бота
     */
    public BotResponse processInput(long userId, String displayName, String userInput) {
        UserProgress user = userProgressRepository.findOrCreate(userId, displayName);
        String normalizedInput = userInput == null ? "" : userInput.trim();

        if (normalizedInput.isEmpty()) {
            return createResponse("Я не получил сообщение.\n\n" + buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_START, COMMAND_HELP, BUTTON_HELP)) {
            return createResponse(getWelcomeMessage(user));
        }

        if (matches(normalizedInput, COMMAND_STATS, BUTTON_STATS)) {
            return createResponse(getCurrentUserStats(user));
        }

        if (matches(normalizedInput, COMMAND_RATING, BUTTON_RATING)) {
            return createResponse(getRating(user));
        }

        if (matches(normalizedInput, COMMAND_QUESTION, BUTTON_QUESTION)) {
            return createResponse(buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_SKIP, BUTTON_SKIP)) {
            return handleSkip(user);
        }

        return handleAnswer(user, normalizedInput);
    }

    /**
     * Обрабатывает пропуск вопроса.
     *
     * @param user прогресс пользователя
     * @return ответ бота
     */
    private BotResponse handleSkip(UserProgress user) {
        Question currentQuestion = questionStorage.getQuestion(user.getCurrentQuestionIndex());
        int completedBefore = user.getCompletedQuestionsCount();
        user.recordAnswer(false, user.getCurrentQuestionIndex());
        user.advanceQuestion(questionStorage.getQuestionsCount());
        userProgressRepository.save(user);

        StringBuilder response = new StringBuilder();
        response.append("Пропускаем вопрос. Правильный ответ: ")
                .append(currentQuestion.getAnswer());

        if (completedBefore < questionStorage.getQuestionsCount()
                && user.getCompletedQuestionsCount() == questionStorage.getQuestionsCount()) {
            response.append("\n\nТы открыл все загадки этого набора!");
        }

        response.append("\n\n").append(buildQuestionPrompt(user));
        return createResponse(response.toString());
    }

    /**
     * Обрабатывает ответ пользователя на загадку.
     *
     * @param user прогресс пользователя
     * @param normalizedInput нормализованный ответ
     * @return ответ бота
     */
    private BotResponse handleAnswer(UserProgress user, String normalizedInput) {
        Question currentQuestion = questionStorage.getQuestion(user.getCurrentQuestionIndex());
        int completedBefore = user.getCompletedQuestionsCount();
        boolean isCorrect = currentQuestion.checkAnswer(normalizedInput);
        user.recordAnswer(isCorrect, user.getCurrentQuestionIndex());
        user.advanceQuestion(questionStorage.getQuestionsCount());
        userProgressRepository.save(user);

        StringBuilder response = new StringBuilder();
        if (isCorrect) {
            response.append("Правильно! Молодец!");
        } else {
            response.append("Неправильно! Правильный ответ: ").append(currentQuestion.getAnswer());
        }

        if (completedBefore < questionStorage.getQuestionsCount()
                && user.getCompletedQuestionsCount() == questionStorage.getQuestionsCount()) {
            response.append("\n\nТы ответил на все загадки этого набора!");
        }

        response.append("\n\n").append(buildQuestionPrompt(user));
        return createResponse(response.toString());
    }

    /**
     * Создает ответ бота с основной клавиатурой.
     *
     * @param text текст ответа
     * @return объект ответа
     */
    private BotResponse createResponse(String text) {
        return new BotResponse(text, botKeyboardFactory.getMainKeyboardJson());
    }

    /**
     * Формирует приветственное сообщение.
     *
     * @param user прогресс пользователя
     * @return текст сообщения
     */
    private String getWelcomeMessage(UserProgress user) {
        return "Привет, " + user.getDisplayName() + "! Я Telegram-бот с загадками.\n" +
                "Отправь ответ обычным сообщением или пользуйся кнопками ниже.\n\n" +
                "Команды:\n" +
                "/help - показать подсказку\n" +
                "/stats - показать твою статистику\n" +
                "/rating - показать рейтинг игроков\n" +
                "/question - повторить текущий вопрос\n" +
                "/skip - пропустить вопрос\n\n" +
                buildQuestionPrompt(user);
    }

    /**
     * Формирует текст текущего вопроса.
     *
     * @param user прогресс пользователя
     * @return текст вопроса
     */
    private String buildQuestionPrompt(UserProgress user) {
        Question question = questionStorage.getQuestion(user.getCurrentQuestionIndex());
        return "Загадка " + (user.getCurrentQuestionIndex() + 1) + "/" + questionStorage.getQuestionsCount() + ":\n" +
                question.getQuestion();
    }

    /**
     * Формирует статистику пользователя.
     *
     * @param user прогресс пользователя
     * @return текст статистики
     */
    private String getCurrentUserStats(UserProgress user) {
        return "Статистика пользователя " + user.getDisplayName() + ":\n" +
                "Правильных ответов: " + user.getCorrectAnswers() + "\n" +
                "Пройдено уникальных вопросов: " + user.getCompletedQuestionsCount() + " из " + questionStorage.getQuestionsCount() + "\n" +
                "Всего ответов: " + user.getTotalAnswers() + "\n" +
                "Рейтинг: " + user.getRating() + "%";
    }

    /**
     * Формирует рейтинг пользователей: топ-10 мест и место текущего пользователя.
     *
     * @param currentUser прогресс текущего пользователя
     * @return текст рейтинга
     */
    private String getRating(UserProgress currentUser) {
        List<UserProgress> users = userProgressRepository.findAll();
        if (users.isEmpty()) {
            return "Рейтинг пока пуст.";
        }

        List<UserProgress> sortedUsers = new ArrayList<UserProgress>(users);
        sortedUsers.sort(Comparator.comparingInt(UserProgress::getRating).reversed()
                .thenComparing(Comparator.comparingInt(UserProgress::getCorrectAnswers).reversed())
                .thenComparing(UserProgress::getDisplayName, String.CASE_INSENSITIVE_ORDER));

        final int topLimit = 10;
        int shownUsers = Math.min(topLimit, sortedUsers.size());

        StringBuilder builder = new StringBuilder("Рейтинг пользователей:\n");
        for (int index = 0; index < shownUsers; index++) {
            appendRatingLine(builder, index + 1, sortedUsers.get(index));
        }

        int currentUserPlace = findPlace(sortedUsers, currentUser.getUserId());
        if (currentUserPlace > 0) {
            builder.append("\nТвое место: ").append(currentUserPlace);
            if (currentUserPlace > topLimit) {
                builder.append('\n');
                appendRatingLine(builder, currentUserPlace, sortedUsers.get(currentUserPlace - 1));
            }
        }

        return builder.toString().trim();
    }

    /**
     * Добавляет в текст одну строку рейтинга с номером места.
     *
     * @param builder формируемый текст
     * @param place место пользователя
     * @param user прогресс пользователя
     */
    private void appendRatingLine(StringBuilder builder, int place, UserProgress user) {
        builder.append(place)
                .append(". ")
                .append(user.getDisplayName())
                .append(" - ")
                .append(user.getRating())
                .append("%, правильных ответов: ")
                .append(user.getCorrectAnswers())
                .append(", уникальных вопросов: ")
                .append(user.getCompletedQuestionsCount())
                .append('\n');
    }

    /**
     * Находит место пользователя в отсортированном списке.
     *
     * @param sortedUsers пользователи, отсортированные по рейтингу
     * @param userId идентификатор искомого пользователя
     * @return место пользователя, начиная с единицы, или -1, если пользователь не найден
     */
    private int findPlace(List<UserProgress> sortedUsers, long userId) {
        for (int index = 0; index < sortedUsers.size(); index++) {
            if (sortedUsers.get(index).getUserId() == userId) {
                return index + 1;
            }
        }
        return -1;
    }

    /**
     * Проверяет, совпадает ли ввод с одним из вариантов.
     *
     * @param input ввод пользователя
     * @param variants допустимые варианты
     * @return true, если ввод совпал
     */
    private boolean matches(String input, String... variants) {
        for (String variant : variants) {
            if (variant.equalsIgnoreCase(input)) {
                return true;
            }
        }
        return false;
    }
}

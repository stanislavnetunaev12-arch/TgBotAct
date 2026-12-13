import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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
     * Команда подсказки.
     */
    private static final String COMMAND_HINT = "/hint";

    /**
     * Команда выбора категории.
     */
    private static final String COMMAND_CATEGORY = "/category";

    /**
     * Команда перезапуска теста.
     */
    private static final String COMMAND_RESET = "/reset";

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
     * Текст кнопки подсказки.
     */
    private static final String BUTTON_HINT = "Подсказка";

    /**
     * Текст кнопки категорий.
     */
    private static final String BUTTON_CATEGORY = "Категории";

    /**
     * Текст кнопки сброса прогресса.
     */
    private static final String BUTTON_RESET = "Сбросить прогресс";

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
     * Генератор случайных чисел для случайного микса.
     */
    private final Random random;

    /**
     * Создает объект логики диалога.
     *
     * @param questionStorage хранилище загадок
     * @param userProgressRepository репозиторий прогресса
     * @param botKeyboardFactory фабрика клавиатур
     */
    public DialogLogic(QuestionStorage questionStorage, UserProgressRepository userProgressRepository,
                       BotKeyboardFactory botKeyboardFactory) {
        this(questionStorage, userProgressRepository, botKeyboardFactory, new Random());
    }

    /**
     * Создает объект логики диалога с заданным генератором случайных чисел.
     *
     * @param questionStorage хранилище загадок
     * @param userProgressRepository репозиторий прогресса
     * @param botKeyboardFactory фабрика клавиатур
     * @param random генератор случайных чисел
     */
    public DialogLogic(QuestionStorage questionStorage, UserProgressRepository userProgressRepository,
                       BotKeyboardFactory botKeyboardFactory, Random random) {
        this.questionStorage = questionStorage;
        this.userProgressRepository = userProgressRepository;
        this.botKeyboardFactory = botKeyboardFactory;
        this.random = random;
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
            ensureSession(user);
            return createResponse("Я не получил сообщение.\n\n" + buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_START)) {
            return handleStart(user);
        }

        if (matches(normalizedInput, COMMAND_HELP, BUTTON_HELP)) {
            ensureSession(user);
            return createResponse(getWelcomeMessage(user));
        }

        if (matches(normalizedInput, COMMAND_STATS, BUTTON_STATS)) {
            return createResponse(getCurrentUserStats(user));
        }

        if (matches(normalizedInput, COMMAND_RATING, BUTTON_RATING)) {
            return createResponse(getRating(user));
        }

        if (matches(normalizedInput, COMMAND_QUESTION, BUTTON_QUESTION)) {
            ensureSession(user);
            return createResponse(buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_HINT, BUTTON_HINT)) {
            return handleHint(user);
        }

        if (matches(normalizedInput, COMMAND_SKIP, BUTTON_SKIP)) {
            return handleSkip(user);
        }

        if (matches(normalizedInput, COMMAND_CATEGORY, BUTTON_CATEGORY)
                || startsWithCommand(normalizedInput, COMMAND_CATEGORY)) {
            return handleCategory(user, normalizedInput);
        }

        if (matches(normalizedInput, COMMAND_RESET, BUTTON_RESET)) {
            return handleReset(user);
        }

        return handleAnswer(user, normalizedInput);
    }

    /**
     * Обрабатывает команду запуска и при необходимости начинает новый тест.
     *
     * @param user прогресс пользователя
     * @return ответ бота
     */
    private BotResponse handleStart(UserProgress user) {
        if (!user.hasSession() || user.isSessionFinished()) {
            startNewTest(user, user.getSelectedCategory());
        }
        return createResponse(getWelcomeMessage(user));
    }

    /**
     * Гарантирует, что у пользователя есть тест, но не перезапускает завершенный тест.
     *
     * @param user прогресс пользователя
     * @return true, если тест был создан
     */
    private boolean ensureSession(UserProgress user) {
        if (!user.hasSession()) {
            startNewTest(user, user.getSelectedCategory());
            return true;
        }
        return false;
    }

    /**
     * Запускает новый тест по категории и сохраняет прогресс.
     *
     * @param user прогресс пользователя
     * @param category категория теста
     */
    private void startNewTest(UserProgress user, String category) {
        String safeCategory = resolveCategory(category);
        if (safeCategory == null) {
            safeCategory = QuestionStorage.RANDOM_MIX_CATEGORY;
        }

        List<Integer> questionIds = questionStorage.createTestQuestionIds(safeCategory, random);
        user.startTest(safeCategory, questionIds);
        userProgressRepository.save(user);
    }

    /**
     * Обрабатывает запрос подсказки.
     *
     * @param user прогресс пользователя
     * @return ответ бота
     */
    private BotResponse handleHint(UserProgress user) {
        ensureSession(user);
        Question question = getCurrentQuestion(user);
        if (question == null) {
            return createResponse(buildFinishedMessage(user));
        }

        if (user.getHintsUsed() >= UserProgress.MAX_HINTS) {
            return createResponse("Все подсказки уже открыты (" + UserProgress.MAX_HINTS + "/"
                    + UserProgress.MAX_HINTS + ").\n" + question.getSecondHint());
        }

        int hintNumber = user.requestHint();
        userProgressRepository.save(user);

        String hintText;
        if (hintNumber == 1) {
            hintText = "Подсказка 1/" + UserProgress.MAX_HINTS + ": " + question.getFirstHint();
        } else {
            hintText = "Подсказка 2/" + UserProgress.MAX_HINTS + ": " + question.getSecondHint();
        }
        return createResponse(hintText);
    }

    /**
     * Обрабатывает пропуск вопроса.
     *
     * @param user прогресс пользователя
     * @return ответ бота
     */
    private BotResponse handleSkip(UserProgress user) {
        ensureSession(user);
        Question currentQuestion = getCurrentQuestion(user);
        if (currentQuestion == null) {
            return createResponse(buildFinishedMessage(user));
        }

        user.recordSkip(currentQuestion.getId());
        boolean finished = user.advanceSession();
        userProgressRepository.save(user);

        StringBuilder response = new StringBuilder("Пропускаем вопрос. Правильный ответ: ")
                .append(currentQuestion.getAnswer());
        if (finished) {
            response.append("\n\n").append(buildFinishedMessage(user));
        } else {
            response.append("\n\n").append(buildQuestionPrompt(user));
        }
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
        ensureSession(user);
        Question currentQuestion = getCurrentQuestion(user);
        if (currentQuestion == null) {
            return createResponse(buildFinishedMessage(user));
        }

        if (currentQuestion.checkAnswer(normalizedInput)) {
            return handleCorrectAnswer(user, currentQuestion);
        }
        return handleWrongAnswer(user, currentQuestion);
    }

    /**
     * Обрабатывает правильный ответ и начисляет баллы.
     *
     * @param user прогресс пользователя
     * @param currentQuestion текущая загадка
     * @return ответ бота
     */
    private BotResponse handleCorrectAnswer(UserProgress user, Question currentQuestion) {
        int hintsUsed = user.getHintsUsed();
        int points = user.getPointsForCurrentQuestion();
        user.recordCorrectAnswer(currentQuestion.getId(), points);
        boolean finished = user.advanceSession();
        userProgressRepository.save(user);

        StringBuilder response = new StringBuilder("Правильно! Начислено: ")
                .append(points)
                .append(" баллов");
        if (hintsUsed > 0) {
            response.append(" (использовано подсказок: ").append(hintsUsed).append(")");
        }
        response.append('.');

        if (finished) {
            response.append("\n\n").append(buildFinishedMessage(user));
        } else {
            response.append("\n\n").append(buildQuestionPrompt(user));
        }
        return createResponse(response.toString());
    }

    /**
     * Обрабатывает неправильный ответ и подсказывает воспользоваться подсказкой после двух ошибок.
     *
     * @param user прогресс пользователя
     * @param currentQuestion текущая загадка
     * @return ответ бота
     */
    private BotResponse handleWrongAnswer(UserProgress user, Question currentQuestion) {
        user.recordWrongAnswer(currentQuestion.getId());
        userProgressRepository.save(user);

        StringBuilder response = new StringBuilder("Неправильно!");
        if (user.getConsecutiveErrors() >= 2) {
            response.append("\nТы ошибся 2 раза подряд. Воспользуйся кнопкой «Подсказка» (/hint).");
        } else {
            response.append("\nПопробуй ещё раз или нажми «Подсказка».");
        }
        return createResponse(response.toString());
    }

    /**
     * Возвращает текущую загадку или null, если тест завершен.
     *
     * @param user прогресс пользователя
     * @return текущая загадка
     */
    private Question getCurrentQuestion(UserProgress user) {
        int questionId = user.getCurrentQuestionId();
        if (questionId < 0) {
            return null;
        }
        return questionStorage.getQuestionById(questionId);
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
                "/hint - открыть подсказку к текущей загадке\n" +
                "/stats - показать твою статистику\n" +
                "/rating - показать рейтинг игроков\n" +
                "/question - повторить текущий вопрос\n" +
                "/skip - пропустить вопрос\n" +
                "/category - выбрать категорию загадок\n" +
                "/reset - пройти текущий тест заново\n\n" +
                buildQuestionPrompt(user);
    }

    /**
     * Формирует текст текущего вопроса.
     *
     * @param user прогресс пользователя
     * @return текст вопроса
     */
    private String buildQuestionPrompt(UserProgress user) {
        Question question = getCurrentQuestion(user);
        if (question == null) {
            return buildFinishedMessage(user);
        }

        return "Загадка " + (user.getSessionPosition() + 1) + "/" + user.getSessionSize()
                + " [" + question.getCategory() + "]:\n" + question.getQuestion();
    }

    /**
     * Формирует итог завершенного теста.
     *
     * @param user прогресс пользователя
     * @return текст итога
     */
    private String buildFinishedMessage(UserProgress user) {
        return "Тест по категории «" + user.getSessionCategory() + "» завершён!\n" +
                "Итоги теста: правильных ответов " + user.getSessionCorrectAnswers() +
                " из " + user.getSessionSize() + ", набрано баллов: " + user.getSessionPoints() + ".\n" +
                "Чтобы пройти тест заново, введи /reset, или выбери новую тему через /category.";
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
                "Всего набрано баллов: " + user.getTotalPoints() + "\n" +
                "Пройдено вопросов: " + user.getSessionPosition() + " из " + user.getSessionSize() + "\n" +
                "Всего ответов: " + user.getTotalAnswers() + "\n" +
                "Рейтинг: " + user.getRating() + "%\n" +
                "Пройденные категории: " + buildCategoryBreakdown(user) + "\n" +
                "Текущий вопрос: " + buildCurrentQuestionLabel(user);
    }

    /**
     * Обрабатывает команду выбора категории.
     *
     * @param user прогресс пользователя
     * @param input ввод пользователя
     * @return ответ бота
     */
    private BotResponse handleCategory(UserProgress user, String input) {
        String argument = getCommandArgument(input, COMMAND_CATEGORY);
        if (argument.isEmpty()) {
            return createResponse(buildCategoryList(user));
        }

        String category = resolveCategory(argument);
        if (category == null) {
            return createResponse("Категория «" + argument + "» не найдена.\n\n" + buildCategoryList(user));
        }

        user.selectCategory(category);
        startNewTest(user, category);
        return createResponse("Выбрана категория «" + category + "». Тест начат!\n\n"
                + buildQuestionPrompt(user));
    }

    /**
     * Перезапускает тест по текущей категории.
     *
     * @param user прогресс пользователя
     * @return ответ бота
     */
    private BotResponse handleReset(UserProgress user) {
        String category = resolveCategory(user.getSelectedCategory());
        if (category == null) {
            category = QuestionStorage.RANDOM_MIX_CATEGORY;
        }

        startNewTest(user, category);
        return createResponse("Тест по категории «" + category + "» начат заново!\n\n"
                + buildQuestionPrompt(user));
    }

    /**
     * Формирует список доступных категорий и отмечает текущую.
     *
     * @param user прогресс пользователя
     * @return текст со списком категорий
     */
    private String buildCategoryList(UserProgress user) {
        StringBuilder builder = new StringBuilder("Выбери категорию загадок (текущая: ")
                .append(user.getSelectedCategory())
                .append("):\n");
        builder.append("- ")
                .append(QuestionStorage.RANDOM_MIX_CATEGORY)
                .append(" (")
                .append(questionStorage.getTestSizeForCategory(QuestionStorage.RANDOM_MIX_CATEGORY))
                .append(")\n");

        for (String category : questionStorage.getCategories()) {
            builder.append("- ")
                    .append(category)
                    .append(" (")
                    .append(questionStorage.getTestSizeForCategory(category))
                    .append(")\n");
        }
        return builder.toString().trim();
    }

    /**
     * Находит категорию по названию без учета регистра.
     *
     * @param rawCategory введенное название
     * @return точное название категории или null
     */
    private String resolveCategory(String rawCategory) {
        if (rawCategory == null || rawCategory.trim().isEmpty()) {
            return null;
        }

        String category = rawCategory.trim();
        if (isRandomMixName(category)) {
            return QuestionStorage.RANDOM_MIX_CATEGORY;
        }

        for (String existingCategory : questionStorage.getCategories()) {
            if (existingCategory.equalsIgnoreCase(category)) {
                return existingCategory;
            }
        }
        return null;
    }

    /**
     * Проверяет, является ли название системной категорией случайного микса.
     *
     * @param category название категории
     * @return true, если это случайный микс
     */
    private boolean isRandomMixName(String category) {
        return category.equalsIgnoreCase(QuestionStorage.RANDOM_MIX_CATEGORY)
                || category.equalsIgnoreCase("микс")
                || category.equalsIgnoreCase("random")
                || category.equalsIgnoreCase("random mix");
    }

    /**
     * Возвращает аргумент команды после её названия.
     *
     * @param input ввод пользователя
     * @param command название команды
     * @return аргумент или пустая строка
     */
    private String getCommandArgument(String input, String command) {
        if (!startsWithCommand(input, command)) {
            return "";
        }
        return input.substring(command.length()).trim();
    }

    /**
     * Проверяет, начинается ли ввод с команды и отделена ли она пробелом.
     *
     * @param input ввод пользователя
     * @param command название команды
     * @return true, если ввод начинается с команды
     */
    private boolean startsWithCommand(String input, String command) {
        if (input.length() < command.length()) {
            return false;
        }
        if (!input.regionMatches(true, 0, command, 0, command.length())) {
            return false;
        }
        return input.length() == command.length()
                || Character.isWhitespace(input.charAt(command.length()));
    }

    /**
     * Формирует разбивку статистики по категориям.
     *
     * @param user прогресс пользователя
     * @return текст разбивки
     */
    private String buildCategoryBreakdown(UserProgress user) {
        Map<String, String> entries = new LinkedHashMap<String, String>();
        for (String category : questionStorage.getCategories()) {
            CategoryProgress progress = user.getCategoryProgress(category);
            if (progress != null) {
                entries.put(category, progress.getLastCorrectAnswers() + "/" + progress.getLastTotalQuestions());
            }
        }

        CategoryProgress randomProgress = user.getCategoryProgress(QuestionStorage.RANDOM_MIX_CATEGORY);
        if (randomProgress != null) {
            entries.put(QuestionStorage.RANDOM_MIX_CATEGORY,
                    randomProgress.getLastCorrectAnswers() + "/" + randomProgress.getLastTotalQuestions());
        }

        if (user.hasSession() && !user.isSessionFinished()) {
            entries.put(user.getSessionCategory(),
                    user.getSessionCorrectAnswers() + "/" + user.getSessionSize());
        }

        if (entries.isEmpty()) {
            return "пока нет";
        }

        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(entry.getKey()).append(" (").append(entry.getValue()).append(')');
        }
        return builder.toString();
    }

    /**
     * Формирует название текущего вопроса для статистики.
     *
     * @param user прогресс пользователя
     * @return категория и номер вопроса
     */
    private String buildCurrentQuestionLabel(UserProgress user) {
        if (!user.hasSession()) {
            return "нет";
        }
        if (user.isSessionFinished()) {
            return "тест завершён";
        }

        Question question = getCurrentQuestion(user);
        if (question == null) {
            return "нет";
        }
        return question.getCategory() + " #" + (user.getSessionPosition() + 1);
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
                .thenComparing(Comparator.comparingInt(UserProgress::getTotalPoints).reversed())
                .thenComparing(UserProgress::getDisplayName, String.CASE_INSENSITIVE_ORDER));

        final int topLimit = 10;
        int shownUsers = Math.min(topLimit, sortedUsers.size());

        StringBuilder builder = new StringBuilder("Рейтинг пользователей (топ-10):\n");
        for (int index = 0; index < shownUsers; index++) {
            appendRatingLine(builder, index + 1, sortedUsers.get(index));
        }

        int currentUserPlace = findPlace(sortedUsers, currentUser.getUserId());
        if (currentUserPlace > 0) {
            builder.append("\nТвоё место в рейтинге: ").append(currentUserPlace);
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
                .append(" место: ")
                .append(user.getDisplayName())
                .append(" — ")
                .append(user.getRating())
                .append("%, ")
                .append(user.getTotalPoints())
                .append(" баллов (правильных: ")
                .append(user.getCorrectAnswers())
                .append('/')
                .append(user.getTotalAnswers())
                .append(")\n");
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

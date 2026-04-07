import java.util.Comparator;
import java.util.List;

public class DialogLogic {
    private static final String COMMAND_START = "/start";
    private static final String COMMAND_HELP = "/help";
    private static final String COMMAND_STATS = "/stats";
    private static final String COMMAND_RATING = "/rating";
    private static final String COMMAND_QUESTION = "/question";
    private static final String COMMAND_SKIP = "/skip";

    private static final String BUTTON_HELP = "Помощь";
    private static final String BUTTON_STATS = "Статистика";
    private static final String BUTTON_RATING = "Рейтинг";
    private static final String BUTTON_QUESTION = "Текущий вопрос";
    private static final String BUTTON_SKIP = "Пропустить";

    private final QuestionStorage questionStorage;
    private final UserProgressRepository userProgressRepository;

    public DialogLogic(QuestionStorage questionStorage, UserProgressRepository userProgressRepository) {
        this.questionStorage = questionStorage;
        this.userProgressRepository = userProgressRepository;
    }

    public BotResponse processInput(long userId, String displayName, String userInput) {
        UserProgress user = userProgressRepository.findOrCreate(userId, displayName);
        String normalizedInput = userInput == null ? "" : userInput.trim();

        if (normalizedInput.isEmpty()) {
            return response("Я не получил сообщение.\n\n" + buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_START, COMMAND_HELP, BUTTON_HELP)) {
            return response(getWelcomeMessage(user));
        }

        if (matches(normalizedInput, COMMAND_STATS, BUTTON_STATS)) {
            return response(getCurrentUserStats(user));
        }

        if (matches(normalizedInput, COMMAND_RATING, BUTTON_RATING)) {
            return response(getRating());
        }

        if (matches(normalizedInput, COMMAND_QUESTION, BUTTON_QUESTION)) {
            return response(buildQuestionPrompt(user));
        }

        if (matches(normalizedInput, COMMAND_SKIP, BUTTON_SKIP)) {
            return handleSkip(user);
        }

        return handleAnswer(user, normalizedInput);
    }

    private BotResponse handleSkip(UserProgress user) {
        QuestionStorage.Question currentQuestion = questionStorage.getQuestion(user.getCurrentQuestionIndex());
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
        return response(response.toString());
    }

    private BotResponse handleAnswer(UserProgress user, String normalizedInput) {
        QuestionStorage.Question currentQuestion = questionStorage.getQuestion(user.getCurrentQuestionIndex());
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
        return response(response.toString());
    }

    private BotResponse response(String text) {
        return new BotResponse(text, BotKeyboardFactory.mainKeyboardJson());
    }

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

    private String buildQuestionPrompt(UserProgress user) {
        QuestionStorage.Question question = questionStorage.getQuestion(user.getCurrentQuestionIndex());
        return "Загадка " + (user.getCurrentQuestionIndex() + 1) + "/" + questionStorage.getQuestionsCount() + ":\n" +
                question.getQuestion();
    }

    private String getCurrentUserStats(UserProgress user) {
        return "Статистика пользователя " + user.getDisplayName() + ":\n" +
                "Правильных ответов: " + user.getCorrectAnswers() + "\n" +
                "Пройдено уникальных вопросов: " + user.getCompletedQuestionsCount() + " из " + questionStorage.getQuestionsCount() + "\n" +
                "Всего ответов: " + user.getTotalAnswers() + "\n" +
                "Рейтинг: " + user.getRating() + "%";
    }

    private String getRating() {
        List<UserProgress> users = userProgressRepository.findAll();
        if (users.isEmpty()) {
            return "Рейтинг пока пуст.";
        }

        StringBuilder builder = new StringBuilder("Рейтинг пользователей:\n");
        users.stream()
                .sorted(Comparator.comparingInt(UserProgress::getRating).reversed()
                        .thenComparing(Comparator.comparingInt(UserProgress::getCorrectAnswers).reversed())
                        .thenComparing(UserProgress::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .forEachOrdered(user -> builder.append(user.getDisplayName())
                        .append(" - ")
                        .append(user.getRating())
                        .append("%, правильных ответов: ")
                        .append(user.getCorrectAnswers())
                        .append(", уникальных вопросов: ")
                        .append(user.getCompletedQuestionsCount())
                        .append('\n'));

        return builder.toString().trim();
    }

    private boolean matches(String input, String... variants) {
        for (String variant : variants) {
            if (variant.equalsIgnoreCase(input)) {
                return true;
            }
        }
        return false;
    }
}

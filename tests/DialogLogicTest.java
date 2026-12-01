import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Модульные тесты логики диалога бота.
 */
class DialogLogicTest {
    /**
     * Проверяет команды запуска и помощи, включая кнопку «Помощь».
     */
    @Test
    @DisplayName("/start и /help показывают список команд и текущую загадку")
    void startAndHelpShowCommands() {
        DialogLogic dialog = createDialog();

        BotResponse start = dialog.processInput(1L, "Анна", "/start");
        Assertions.assertTrue(start.getText().contains("Анна"));
        Assertions.assertTrue(start.getText().contains("/stats"));
        Assertions.assertTrue(start.getText().contains("/rating"));
        Assertions.assertTrue(start.getText().contains("Загадка 1/5"));

        BotResponse help = dialog.processInput(1L, "Анна", "Помощь");
        Assertions.assertTrue(help.getText().contains("/help"));
        Assertions.assertTrue(help.getText().contains("/skip"));
        Assertions.assertTrue(help.getReplyMarkupJson().contains("Статистика"));
    }

    /**
     * Проверяет команду повтора текущего вопроса и клавиатуру.
     */
    @Test
    @DisplayName("/question и кнопка «Текущий вопрос» показывают загадку")
    void questionCommandShowsCurrentQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "Текущий вопрос");

        Assertions.assertTrue(response.getText().contains("Загадка 1/5"));
        Assertions.assertTrue(response.getText().contains("Что идет без ног?"));
        Assertions.assertTrue(response.getReplyMarkupJson().contains("Текущий вопрос"));
        Assertions.assertTrue(response.getReplyMarkupJson().contains("Пропустить"));
    }

    /**
     * Проверяет обработку правильного ответа.
     */
    @Test
    @DisplayName("Правильный ответ увеличивает статистику и открывает следующий вопрос")
    void correctAnswerIsCounted() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", " ВРЕМЯ ");

        Assertions.assertTrue(response.getText().contains("Правильно! Молодец!"));
        Assertions.assertTrue(response.getText().contains("Загадка 2/5"));
        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Правильных ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Пройдено уникальных вопросов: 1 из 5"));
        Assertions.assertTrue(stats.getText().contains("Всего ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Рейтинг: 100%"));
    }

    /**
     * Проверяет обработку неправильного ответа.
     */
    @Test
    @DisplayName("Неправильный ответ показывает правильный и не повышает рейтинг")
    void wrongAnswerShowsCorrectAnswer() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "не знаю");

        Assertions.assertTrue(response.getText().contains("Неправильно! Правильный ответ: время"));
        Assertions.assertTrue(response.getText().contains("Загадка 2/5"));
        BotResponse stats = dialog.processInput(1L, "Анна", "Статистика");
        Assertions.assertTrue(stats.getText().contains("Правильных ответов: 0"));
        Assertions.assertTrue(stats.getText().contains("Всего ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Рейтинг: 0%"));
    }

    /**
     * Проверяет пропуск вопроса кнопкой и командой.
     */
    @Test
    @DisplayName("Пропуск вопроса показывает ответ и переходит дальше")
    void skipAdvancesQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse byButton = dialog.processInput(1L, "Анна", "Пропустить");
        Assertions.assertTrue(byButton.getText().contains("Правильный ответ: время"));
        Assertions.assertTrue(byButton.getText().contains("Загадка 2/5"));

        BotResponse byCommand = dialog.processInput(1L, "Анна", "/skip");
        Assertions.assertTrue(byCommand.getText().contains("Правильный ответ: молчание"));
        Assertions.assertTrue(byCommand.getText().contains("Загадка 3/5"));
    }

    /**
     * Проверяет, что пустой ввод не считается ответом.
     */
    @Test
    @DisplayName("Пустой ввод не меняет статистику")
    void emptyInputDoesNotChangeStats() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "   ");

        Assertions.assertTrue(response.getText().contains("Я не получил сообщение"));
        Assertions.assertTrue(response.getText().contains("Загадка 1/5"));
        Assertions.assertTrue(dialog.processInput(1L, "Анна", "/stats").getText().contains("Всего ответов: 0"));
    }

    /**
     * Проверяет сообщение после прохождения всех загадок набора.
     */
    @Test
    @DisplayName("После последней загадки показывается сообщение о завершении")
    void allQuestionsCompletedMessage() {
        DialogLogic dialog = createDialog();

        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(1L, "Анна", "молчание");
        dialog.processInput(1L, "Анна", "яма");
        dialog.processInput(1L, "Анна", "лампочка");
        BotResponse last = dialog.processInput(1L, "Анна", "ель");

        Assertions.assertTrue(last.getText().contains("Ты ответил на все загадки этого набора!"));
        Assertions.assertTrue(last.getText().contains("Загадка 1/5"));
    }

    /**
     * Проверяет общий рейтинг пользователей, нумерацию мест и порядок сортировки.
     */
    @Test
    @DisplayName("/rating сортирует пользователей по рейтингу и нумерует места")
    void ratingIsSortedByPercentage() {
        DialogLogic dialog = createDialog();

        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(2L, "Борис", "не знаю");

        BotResponse rating = dialog.processInput(1L, "Анна", "/rating");

        Assertions.assertEquals(
                "Рейтинг пользователей:\n"
                        + "1. Анна - 100%, правильных ответов: 1, уникальных вопросов: 1\n"
                        + "2. Борис - 0%, правильных ответов: 0, уникальных вопросов: 1\n"
                        + "\n"
                        + "Твое место: 1",
                rating.getText()
        );
    }

    /**
     * Проверяет, что показываются только первые десять мест и место пользователя вне топ-10.
     */
    @Test
    @DisplayName("/rating показывает топ-10 и свое место пользователя вне топ-10")
    void ratingShowsTopTenAndCurrentUserPlace() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        for (int index = 1; index <= 11; index++) {
            UserProgress user = repository.findOrCreate(index, "Игрок" + index);
            user.recordAnswer(true, 0);
            repository.save(user);
        }

        DialogLogic dialog = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        BotResponse rating = dialog.processInput(12L, "Аутсайдер", "/rating");

        String text = rating.getText();
        Assertions.assertTrue(text.contains("1. "));
        Assertions.assertTrue(text.contains("10. "));
        Assertions.assertFalse(text.contains("11. "));
        Assertions.assertTrue(text.contains("Твое место: 12"));
        Assertions.assertTrue(text.contains("12. Аутсайдер - 0%, правильных ответов: 0, уникальных вопросов: 0"));
    }

    /**
     * Проверяет, что прогресс сохраняется между экземплярами логики диалога.
     */
    @Test
    @DisplayName("Прогресс доступен новому экземпляру DialogLogic с тем же репозиторием")
    void progressIsSharedBetweenDialogInstances() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();

        DialogLogic first = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        first.processInput(42L, "Игрок", "время");

        DialogLogic second = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        BotResponse stats = second.processInput(42L, "Игрок", "/stats");

        Assertions.assertTrue(stats.getText().contains("Правильных ответов: 1"));
        Assertions.assertTrue(second.processInput(42L, "Игрок", "/question").getText().contains("Загадка 2/5"));
    }

    /**
     * Создаёт логику диалога с чистой тестовой памятью.
     *
     * @return логика диалога для теста
     */
    private DialogLogic createDialog() {
        return new DialogLogic(new QuestionStorage(), new InMemoryUserProgressRepository(), new BotKeyboardFactory());
    }
}


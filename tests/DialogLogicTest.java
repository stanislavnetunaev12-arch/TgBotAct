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
        Assertions.assertTrue(start.getText().contains("/hint"));
        Assertions.assertTrue(start.getText().contains("/category"));
        Assertions.assertTrue(start.getText().contains("/reset"));
        Assertions.assertTrue(start.getText().contains("Загадка 1/5 [Логика]"));

        BotResponse help = dialog.processInput(1L, "Анна", "Помощь");
        Assertions.assertTrue(help.getText().contains("/help"));
        Assertions.assertTrue(help.getText().contains("/skip"));
        Assertions.assertTrue(help.getReplyMarkupJson().contains("Подсказка"));
        Assertions.assertTrue(help.getReplyMarkupJson().contains("Категории"));
        Assertions.assertTrue(help.getReplyMarkupJson().contains("Сбросить прогресс"));
    }

    /**
     * Проверяет команду повтора текущего вопроса и клавиатуру.
     */
    @Test
    @DisplayName("/question и кнопка «Текущий вопрос» показывают загадку")
    void questionCommandShowsCurrentQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "Текущий вопрос");

        Assertions.assertTrue(response.getText().contains("Загадка 1/5 [Логика]"));
        Assertions.assertTrue(response.getText().contains("Что идет без ног?"));
        Assertions.assertTrue(response.getReplyMarkupJson().contains("Текущий вопрос"));
        Assertions.assertTrue(response.getReplyMarkupJson().contains("Пропустить"));
    }

    /**
     * Проверяет, что правильный ответ без подсказок даёт 100 баллов.
     */
    @Test
    @DisplayName("Правильный ответ без подсказок даёт 100 баллов")
    void correctAnswerGivesHundredPoints() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", " ВРЕМЯ ");

        Assertions.assertTrue(response.getText().contains("Правильно! Начислено: 100 баллов."));
        Assertions.assertTrue(response.getText().contains("Загадка 2/5 [Логика]"));
        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Правильных ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Всего набрано баллов: 100"));
        Assertions.assertTrue(stats.getText().contains("Пройдено вопросов: 1 из 5"));
        Assertions.assertTrue(stats.getText().contains("Всего ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Рейтинг: 100%"));
        Assertions.assertTrue(stats.getText().contains("Логика (1/5)"));
        Assertions.assertTrue(stats.getText().contains("Текущий вопрос: Логика #2"));
    }

    /**
     * Проверяет, что неправильный ответ не переводит к следующему вопросу.
     */
    @Test
    @DisplayName("Неправильный ответ оставляет пользователя на том же вопросе")
    void wrongAnswerDoesNotAdvanceQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "не знаю");

        Assertions.assertTrue(response.getText().contains("Неправильно!"));
        Assertions.assertFalse(response.getText().contains("Загадка 2/5"));
        BotResponse stats = dialog.processInput(1L, "Анна", "Статистика");
        Assertions.assertTrue(stats.getText().contains("Правильных ответов: 0"));
        Assertions.assertTrue(stats.getText().contains("Всего набрано баллов: 0"));
        Assertions.assertTrue(stats.getText().contains("Всего ответов: 1"));
        Assertions.assertTrue(stats.getText().contains("Рейтинг: 0%"));
    }

    /**
     * Проверяет предложение подсказки после двух ошибок подряд.
     */
    @Test
    @DisplayName("После двух ошибок подряд бот предлагает подсказку")
    void twoWrongAnswersSuggestHint() {
        DialogLogic dialog = createDialog();

        dialog.processInput(1L, "Анна", "лопата");
        BotResponse secondWrong = dialog.processInput(1L, "Анна", "канава");

        Assertions.assertTrue(secondWrong.getText().contains("Ты ошибся 2 раза подряд"));
        Assertions.assertTrue(secondWrong.getText().contains("/hint"));
        Assertions.assertTrue(secondWrong.getText().contains("«Подсказка»"));
    }

    /**
     * Проверяет последовательное открытие двух подсказок и штраф к баллам.
     */
    @Test
    @DisplayName("Две подсказки открываются по шагам и дают 40 баллов за ответ")
    void hintsReducePoints() {
        DialogLogic dialog = createDialog();
        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(1L, "Анна", "молчание");

        BotResponse firstHint = dialog.processInput(1L, "Анна", "/hint");
        Assertions.assertTrue(firstHint.getText().contains("Подсказка 1/2: Это углубление в земле."));

        BotResponse secondHint = dialog.processInput(1L, "Анна", "Подсказка");
        Assertions.assertTrue(secondHint.getText().contains("Подсказка 2/2: Слово из 3 букв: я*а"));

        BotResponse thirdHint = dialog.processInput(1L, "Анна", "/hint");
        Assertions.assertTrue(thirdHint.getText().contains("Все подсказки уже открыты (2/2)."));
        Assertions.assertTrue(thirdHint.getText().contains("Слово из 3 букв: я*а"));

        BotResponse correct = dialog.processInput(1L, "Анна", "яма");
        Assertions.assertTrue(correct.getText().contains("Начислено: 40 баллов"));
        Assertions.assertTrue(correct.getText().contains("использовано подсказок: 2"));
        Assertions.assertTrue(correct.getText().contains("Загадка 4/5 [Логика]"));
    }

    /**
     * Проверяет пропуск вопроса: баллы не начисляются, вопрос меняется.
     */
    @Test
    @DisplayName("Пропуск вопроса не начисляет баллы")
    void skipGivesZeroPoints() {
        DialogLogic dialog = createDialog();

        BotResponse byButton = dialog.processInput(1L, "Анна", "Пропустить");
        Assertions.assertTrue(byButton.getText().contains("Правильный ответ: время"));
        Assertions.assertTrue(byButton.getText().contains("Загадка 2/5 [Логика]"));

        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Всего набрано баллов: 0"));
        Assertions.assertTrue(stats.getText().contains("Всего ответов: 1"));
    }

    /**
     * Проверяет сброс счётчиков подсказок при переходе к следующей загадке.
     */
    @Test
    @DisplayName("Подсказки и ошибки сбрасываются на следующем вопросе")
    void countersResetOnNextQuestion() {
        DialogLogic dialog = createDialog();
        dialog.processInput(1L, "Анна", "/hint");
        dialog.processInput(1L, "Анна", "время");

        BotResponse hint = dialog.processInput(1L, "Анна", "/hint");

        Assertions.assertTrue(hint.getText().contains("Подсказка 1/2"));
        Assertions.assertFalse(hint.getText().contains("Подсказка 2/2"));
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
        Assertions.assertTrue(response.getText().contains("Загадка 1/5 [Логика]"));
        Assertions.assertTrue(dialog.processInput(1L, "Анна", "/stats").getText().contains("Всего ответов: 0"));
    }

    /**
     * Проверяет сообщение после прохождения всех загадок и запуск нового теста командой /start.
     */
    @Test
    @DisplayName("После последней загадки показывается итог, /start начинает новый тест")
    void allQuestionsCompletedMessage() {
        DialogLogic dialog = createDialog();
        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(1L, "Анна", "молчание");
        dialog.processInput(1L, "Анна", "яма");
        dialog.processInput(1L, "Анна", "лампочка");
        BotResponse last = dialog.processInput(1L, "Анна", "ель");

        Assertions.assertTrue(last.getText().contains("Тест по категории «Логика» завершён!"));
        Assertions.assertTrue(last.getText().contains("Итоги теста: правильных ответов 5 из 5"));
        Assertions.assertTrue(last.getText().contains("набрано баллов: 500"));
        Assertions.assertTrue(last.getText().contains("/reset"));
        Assertions.assertTrue(last.getText().contains("/category"));
        Assertions.assertFalse(last.getText().contains("Загадка 1/5"));

        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Логика (5/5)"));

        BotResponse restarted = dialog.processInput(1L, "Анна", "/start");
        Assertions.assertTrue(restarted.getText().contains("Загадка 1/5 [Логика]"));
    }

    /**
     * Проверяет, что /category без аргумента показывает категории и текущий выбор.
     */
    @Test
    @DisplayName("/category показывает категории и текущий выбор")
    void categoryListShowsCategoriesAndCurrentChoice() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "/category");

        String text = response.getText();
        Assertions.assertTrue(text.contains("текущая: Логика"));
        Assertions.assertTrue(text.contains("Случайный микс"));
        Assertions.assertTrue(text.contains("Логика"));
        Assertions.assertTrue(text.contains("Слова"));
        Assertions.assertTrue(text.contains("IT"));
        Assertions.assertTrue(text.contains("(5)"));
    }

    /**
     * Проверяет переключение категории и запуск теста по ней.
     */
    @Test
    @DisplayName("/category IT переключает категорию и начинает тест")
    void categoryCommandStartsSelectedTest() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "/category IT");

        Assertions.assertTrue(response.getText().contains("Выбрана категория «IT»"));
        Assertions.assertTrue(response.getText().contains("Загадка 1/5 [IT]"));
        Assertions.assertTrue(response.getText().contains("Какой протокол работает поверх UDP и используется в HTTP/3?"));

        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Текущий вопрос: IT #1"));
        Assertions.assertTrue(stats.getText().contains("IT (0/5)"));
    }

    /**
     * Проверяет сообщение о неизвестной категории.
     */
    @Test
    @DisplayName("Неизвестная категория не меняет текущий тест")
    void unknownCategoryShowsError() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "/category Спорт");

        Assertions.assertTrue(response.getText().contains("Категория «Спорт» не найдена"));
        Assertions.assertTrue(response.getText().contains("текущая: Логика"));
    }

    /**
     * Проверяет перезапуск текущей категории командой /reset.
     */
    @Test
    @DisplayName("/reset начинает тест текущей категории заново")
    void resetRestartsCurrentTest() {
        DialogLogic dialog = createDialog();
        dialog.processInput(1L, "Анна", "время");

        BotResponse response = dialog.processInput(1L, "Анна", "Сбросить прогресс");

        Assertions.assertTrue(response.getText().contains("Тест по категории «Логика» начат заново!"));
        Assertions.assertTrue(response.getText().contains("Загадка 1/5 [Логика]"));
        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        Assertions.assertTrue(stats.getText().contains("Всего набрано баллов: 100"));
        Assertions.assertTrue(stats.getText().contains("Логика (0/5)"));
    }

    /**
     * Проверяет, что без выбранной категории стартует случайный микс.
     */
    @Test
    @DisplayName("Новый пользователь начинает со случайного микса")
    void defaultCategoryStartsRandomMix() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        DialogLogic dialog = new DialogLogic(new QuestionStorage(), repository,
                new BotKeyboardFactory());

        BotResponse response = dialog.processInput(7L, "Новый", "/start");

        Assertions.assertTrue(response.getText().contains("Загадка 1/5"));
        Assertions.assertTrue(response.getText().contains("[Логика]")
                || response.getText().contains("[Слова]")
                || response.getText().contains("[IT]"));
    }

    /**
     * Проверяет, что при равном рейтинге выше тот, у кого больше баллов.
     */
    @Test
    @DisplayName("/rating при равном рейтинге сортирует по баллам")
    void ratingUsesPointsAsTieBreaker() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        UserProgress anna = repository.findOrCreate(1L, "Анна");
        anna.recordCorrectAnswer(1, 100);
        repository.save(anna);
        UserProgress boris = repository.findOrCreate(2L, "Борис");
        boris.recordCorrectAnswer(2, 70);
        repository.save(boris);

        DialogLogic dialog = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        BotResponse rating = dialog.processInput(1L, "Анна", "/rating");

        Assertions.assertTrue(rating.getText().contains("1 место: Анна — 100%, 100 баллов (правильных: 1/1)"));
        Assertions.assertTrue(rating.getText().contains("2 место: Борис — 100%, 70 баллов (правильных: 1/1)"));
        Assertions.assertTrue(rating.getText().contains("Твоё место в рейтинге: 1"));
    }

    /**
     * Проверяет, что показываются только первые десять мест и место пользователя вне топ-10.
     */
    @Test
    @DisplayName("/rating показывает топ-10 и своё место пользователя вне топ-10")
    void ratingShowsTopTenAndCurrentUserPlace() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        for (int index = 1; index <= 11; index++) {
            UserProgress user = repository.findOrCreate(index, "Игрок" + index);
            user.recordCorrectAnswer(0, 100);
            repository.save(user);
        }

        DialogLogic dialog = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        BotResponse rating = dialog.processInput(12L, "Аутсайдер", "/rating");

        String text = rating.getText();
        Assertions.assertTrue(text.contains("1 место: "));
        Assertions.assertTrue(text.contains("10 место: "));
        Assertions.assertFalse(text.contains("11 место: "));
        Assertions.assertTrue(text.contains("Твоё место в рейтинге: 12"));
        Assertions.assertTrue(text.contains("12 место: Аутсайдер — 0%, 0 баллов (правильных: 0/0)"));
    }

    /**
     * Проверяет, что прогресс сохраняется между экземплярами логики диалога.
     */
    @Test
    @DisplayName("Прогресс доступен новому экземпляру DialogLogic с тем же репозиторием")
    void progressIsSharedBetweenDialogInstances() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        UserProgress user = repository.findOrCreate(42L, "Игрок");
        user.selectCategory("Логика");
        repository.save(user);

        DialogLogic first = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        first.processInput(42L, "Игрок", "время");

        DialogLogic second = new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
        BotResponse stats = second.processInput(42L, "Игрок", "/stats");

        Assertions.assertTrue(stats.getText().contains("Всего набрано баллов: 100"));
        Assertions.assertTrue(second.processInput(42L, "Игрок", "/question").getText()
                .contains("Загадка 2/5 [Логика]"));
    }

    /**
     * Создаёт логику диалога с чистой тестовой памятью и выбранной категорией «Логика».
     *
     * @return логика диалога для теста
     */
    private DialogLogic createDialog() {
        InMemoryUserProgressRepository repository = new InMemoryUserProgressRepository();
        UserProgress user = repository.findOrCreate(1L, "Анна");
        user.selectCategory("Логика");
        repository.save(user);
        return new DialogLogic(new QuestionStorage(), repository, new BotKeyboardFactory());
    }
}

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertTrue(start.getText().contains("Анна"));
        assertTrue(start.getText().contains("/stats"));
        assertTrue(start.getText().contains("/rating"));
        assertTrue(start.getText().contains("Загадка 1/5"));

        BotResponse help = dialog.processInput(1L, "Анна", "Помощь");
        assertTrue(help.getText().contains("/help"));
        assertTrue(help.getText().contains("/skip"));
        assertTrue(help.getReplyMarkupJson().contains("Статистика"));
    }

    /**
     * Проверяет команду повтора текущего вопроса и клавиатуру.
     */
    @Test
    @DisplayName("/question и кнопка «Текущий вопрос» показывают загадку")
    void questionCommandShowsCurrentQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "Текущий вопрос");

        assertTrue(response.getText().contains("Загадка 1/5"));
        assertTrue(response.getText().contains("Что идет без ног?"));
        assertTrue(response.getReplyMarkupJson().contains("Текущий вопрос"));
        assertTrue(response.getReplyMarkupJson().contains("Пропустить"));
    }

    /**
     * Проверяет обработку правильного ответа.
     */
    @Test
    @DisplayName("Правильный ответ увеличивает статистику и открывает следующий вопрос")
    void correctAnswerIsCounted() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", " ВРЕМЯ ");

        assertTrue(response.getText().contains("Правильно! Молодец!"));
        assertTrue(response.getText().contains("Загадка 2/5"));
        BotResponse stats = dialog.processInput(1L, "Анна", "/stats");
        assertTrue(stats.getText().contains("Правильных ответов: 1"));
        assertTrue(stats.getText().contains("Пройдено уникальных вопросов: 1 из 5"));
        assertTrue(stats.getText().contains("Всего ответов: 1"));
        assertTrue(stats.getText().contains("Рейтинг: 100%"));
    }

    /**
     * Проверяет обработку неправильного ответа.
     */
    @Test
    @DisplayName("Неправильный ответ показывает правильный и не повышает рейтинг")
    void wrongAnswerShowsCorrectAnswer() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "не знаю");

        assertTrue(response.getText().contains("Неправильно! Правильный ответ: время"));
        assertTrue(response.getText().contains("Загадка 2/5"));
        BotResponse stats = dialog.processInput(1L, "Анна", "Статистика");
        assertTrue(stats.getText().contains("Правильных ответов: 0"));
        assertTrue(stats.getText().contains("Всего ответов: 1"));
        assertTrue(stats.getText().contains("Рейтинг: 0%"));
    }

    /**
     * Проверяет пропуск вопроса кнопкой и командой.
     */
    @Test
    @DisplayName("Пропуск вопроса показывает ответ и переходит дальше")
    void skipAdvancesQuestion() {
        DialogLogic dialog = createDialog();

        BotResponse byButton = dialog.processInput(1L, "Анна", "Пропустить");
        assertTrue(byButton.getText().contains("Правильный ответ: время"));
        assertTrue(byButton.getText().contains("Загадка 2/5"));

        BotResponse byCommand = dialog.processInput(1L, "Анна", "/skip");
        assertTrue(byCommand.getText().contains("Правильный ответ: молчание"));
        assertTrue(byCommand.getText().contains("Загадка 3/5"));
    }

    /**
     * Проверяет, что пустой ввод не считается ответом.
     */
    @Test
    @DisplayName("Пустой ввод не меняет статистику")
    void emptyInputDoesNotChangeStats() {
        DialogLogic dialog = createDialog();

        BotResponse response = dialog.processInput(1L, "Анна", "   ");

        assertTrue(response.getText().contains("Я не получил сообщение"));
        assertTrue(response.getText().contains("Загадка 1/5"));
        assertTrue(dialog.processInput(1L, "Анна", "/stats").getText().contains("Всего ответов: 0"));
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

        assertTrue(last.getText().contains("Ты ответил на все загадки этого набора!"));
        assertTrue(last.getText().contains("Загадка 1/5"));
    }

    /**
     * Проверяет общий рейтинг пользователей и порядок сортировки.
     */
    @Test
    @DisplayName("/rating сортирует пользователей по рейтингу")
    void ratingIsSortedByPercentage() {
        DialogLogic dialog = createDialog();

        dialog.processInput(1L, "Анна", "время");
        dialog.processInput(2L, "Борис", "не знаю");

        BotResponse rating = dialog.processInput(1L, "Анна", "/rating");
        String text = rating.getText();

        assertTrue(text.contains("Рейтинг пользователей:"));
        assertTrue(text.contains("Анна - 100%"));
        assertTrue(text.contains("Борис - 0%"));
        assertTrue(text.indexOf("Анна") < text.indexOf("Борис"));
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

        assertTrue(stats.getText().contains("Правильных ответов: 1"));
        assertTrue(second.processInput(42L, "Игрок", "/question").getText().contains("Загадка 2/5"));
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

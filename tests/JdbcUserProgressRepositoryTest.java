import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Модульные тесты сохранения прогресса в SQLite.
 *
 * <p>Используется временный файл SQLite, поэтому внешняя база данных и сеть не нужны.</p>
 */
class JdbcUserProgressRepositoryTest {
    /**
     * Проверяет восстановление профиля, категории, подсказок и хода теста после перезапуска.
     *
     * @param tempDir временная папка теста
     */
    @Test
    @DisplayName("SQLite восстанавливает профиль, категорию и прогресс теста")
    void restoresProgressAfterRestart(@TempDir Path tempDir) {
        DatabaseConfig config = createConfig(tempDir.resolve("bot_test.db"));
        DatabaseManager databaseManager = new DatabaseManager(config);
        databaseManager.initialize();

        JdbcUserProgressRepository firstRepository = new JdbcUserProgressRepository(databaseManager);
        UserProgress user = firstRepository.findOrCreate(77L, "Игрок");
        user.selectCategory("IT");
        user.startTest("IT", List.of(11, 12, 13));
        user.requestHint();
        user.requestHint();
        user.recordWrongAnswer(11);
        firstRepository.save(user);

        JdbcUserProgressRepository secondRepository = new JdbcUserProgressRepository(
                new DatabaseManager(config));
        UserProgress restored = secondRepository.findOrCreate(77L, "Игрок");

        Assertions.assertEquals("IT", restored.getSelectedCategory());
        Assertions.assertEquals("IT", restored.getSessionCategory());
        Assertions.assertEquals(List.of(11, 12, 13), restored.getSessionQuestionIds());
        Assertions.assertEquals(0, restored.getSessionPosition());
        Assertions.assertEquals(11, restored.getCurrentQuestionId());
        Assertions.assertEquals(2, restored.getHintsUsed());
        Assertions.assertEquals(1, restored.getConsecutiveErrors());
        Assertions.assertEquals(0, restored.getTotalPoints());
        Assertions.assertEquals(1, restored.getTotalAnswers());
        Assertions.assertEquals(1, restored.getCompletedQuestionsCount());
        Assertions.assertTrue(restored.getCategoryResults().isEmpty());

        restored.recordCorrectAnswer(11, 40);
        restored.advanceSession();
        secondRepository.save(restored);

        JdbcUserProgressRepository thirdRepository = new JdbcUserProgressRepository(
                new DatabaseManager(config));
        UserProgress afterAnswer = thirdRepository.findOrCreate(77L, "Игрок");

        Assertions.assertEquals(40, afterAnswer.getTotalPoints());
        Assertions.assertEquals(40, afterAnswer.getSessionPoints());
        Assertions.assertEquals(1, afterAnswer.getCorrectAnswers());
        Assertions.assertEquals(2, afterAnswer.getTotalAnswers());
        Assertions.assertEquals(1, afterAnswer.getSessionPosition());
        Assertions.assertEquals(12, afterAnswer.getCurrentQuestionId());
        Assertions.assertEquals(0, afterAnswer.getHintsUsed());
        Assertions.assertEquals(0, afterAnswer.getConsecutiveErrors());
        Assertions.assertFalse(afterAnswer.isSessionFinished());

        afterAnswer.recordCorrectAnswer(12, 100);
        afterAnswer.advanceSession();
        afterAnswer.recordSkip(13);
        boolean finished = afterAnswer.advanceSession();
        thirdRepository.save(afterAnswer);

        JdbcUserProgressRepository fourthRepository = new JdbcUserProgressRepository(
                new DatabaseManager(config));
        UserProgress afterFinish = fourthRepository.findOrCreate(77L, "Игрок");

        Assertions.assertTrue(finished);
        Assertions.assertTrue(afterFinish.isSessionFinished());
        Assertions.assertEquals(-1, afterFinish.getCurrentQuestionId());
        Assertions.assertEquals(140, afterFinish.getTotalPoints());
        Assertions.assertEquals(1, afterFinish.getCategoryProgress("IT").getCompletedTests());
        Assertions.assertEquals(2, afterFinish.getCategoryProgress("IT").getLastCorrectAnswers());
        Assertions.assertEquals(3, afterFinish.getCategoryProgress("IT").getLastTotalQuestions());
        Assertions.assertEquals(140, afterFinish.getCategoryProgress("IT").getTotalPoints());

        List<UserProgress> allUsers = fourthRepository.findAll();
        Assertions.assertEquals(1, allUsers.size());
        Assertions.assertEquals("Игрок", allUsers.get(0).getDisplayName());
        Assertions.assertEquals(140, allUsers.get(0).getTotalPoints());
    }

    /**
     * Создает конфигурацию SQLite для временного файла.
     *
     * @param databaseFile путь к файлу базы данных
     * @return конфигурация базы данных
     */
    private DatabaseConfig createConfig(Path databaseFile) {
        String jdbcUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath().toString().replace('\\', '/');
        return new DatabaseConfig(DatabaseDialect.SQLITE, jdbcUrl, new Properties());
    }
}

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Класс для хранения прогресса пользователей в базе данных.
 */
public class JdbcUserProgressRepository implements UserProgressRepository {
    /**
     * Список колонок профиля пользователя.
     */
    private static final String USER_COLUMNS =
            "user_id, display_name, total_points, correct_answers, total_answers, selected_category, " +
                    "session_category, session_position, session_correct_answers, session_points, " +
                    "session_finished, hints_used, consecutive_errors";

    /**
     * Менеджер базы данных.
     */
    private final DatabaseManager databaseManager;

    /**
     * Создает репозиторий прогресса пользователей.
     *
     * @param databaseManager менеджер базы данных
     */
    public JdbcUserProgressRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Находит пользователя или создает нового.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @return прогресс пользователя
     */
    @Override
    public UserProgress findOrCreate(long userId, String displayName) {
        try (Connection connection = databaseManager.openConnection()) {
            UserProgress existing = loadUser(connection, userId);
            if (existing != null) {
                existing.updateDisplayName(displayName);
                save(connection, existing);
                return existing;
            }

            UserProgress created = new UserProgress(userId, displayName);
            save(connection, created);
            return created;
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось загрузить пользователя из БД", exception);
        }
    }

    /**
     * Сохраняет прогресс пользователя.
     *
     * @param userProgress прогресс пользователя
     */
    @Override
    public void save(UserProgress userProgress) {
        try (Connection connection = databaseManager.openConnection()) {
            save(connection, userProgress);
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось сохранить пользователя в БД", exception);
        }
    }

    /**
     * Возвращает список всех пользователей.
     *
     * @return список прогресса пользователей
     */
    @Override
    public List<UserProgress> findAll() {
        List<UserProgress> users = new ArrayList<UserProgress>();
        try (Connection connection = databaseManager.openConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT " + USER_COLUMNS + " FROM users");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(readUser(connection, resultSet));
            }
            return users;
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось загрузить рейтинг из БД", exception);
        }
    }

    /**
     * Загружает пользователя из базы данных.
     *
     * @param connection подключение к БД
     * @param userId идентификатор пользователя
     * @return прогресс пользователя или null
     * @throws SQLException если запрос не выполнен
     */
    private UserProgress loadUser(Connection connection, long userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + USER_COLUMNS + " FROM users WHERE user_id = ?")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return readUser(connection, resultSet);
            }
        }
    }

    /**
     * Создает объект прогресса по текущей строке результата.
     *
     * @param connection подключение к БД
     * @param resultSet строка результата
     * @return прогресс пользователя
     * @throws SQLException если чтение не удалось
     */
    private UserProgress readUser(Connection connection, ResultSet resultSet) throws SQLException {
        long userId = resultSet.getLong("user_id");
        return new UserProgress(
                userId,
                resultSet.getString("display_name"),
                resultSet.getInt("total_points"),
                resultSet.getInt("correct_answers"),
                resultSet.getInt("total_answers"),
                loadCompletedQuestions(connection, userId),
                resultSet.getString("selected_category"),
                resultSet.getString("session_category"),
                loadSessionQuestionIds(connection, userId),
                resultSet.getInt("session_position"),
                resultSet.getInt("session_correct_answers"),
                resultSet.getInt("session_points"),
                resultSet.getInt("session_finished") != 0,
                resultSet.getInt("hints_used"),
                resultSet.getInt("consecutive_errors"),
                loadCategoryResults(connection, userId)
        );
    }

    /**
     * Загружает список пройденных вопросов пользователя.
     *
     * @param connection подключение к БД
     * @param userId идентификатор пользователя
     * @return набор идентификаторов вопросов
     * @throws SQLException если запрос не выполнен
     */
    private Set<Integer> loadCompletedQuestions(Connection connection, long userId) throws SQLException {
        Set<Integer> completedQuestions = new HashSet<Integer>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT question_index FROM completed_questions WHERE user_id = ?")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    completedQuestions.add(resultSet.getInt("question_index"));
                }
            }
        }
        return completedQuestions;
    }

    /**
     * Загружает вопросы текущего теста пользователя.
     *
     * @param connection подключение к БД
     * @param userId идентификатор пользователя
     * @return идентификаторы вопросов в порядке прохождения
     * @throws SQLException если запрос не выполнен
     */
    private List<Integer> loadSessionQuestionIds(Connection connection, long userId) throws SQLException {
        List<Integer> questionIds = new ArrayList<Integer>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT question_id FROM session_questions WHERE user_id = ? ORDER BY position")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    questionIds.add(resultSet.getInt("question_id"));
                }
            }
        }
        return questionIds;
    }

    /**
     * Загружает итоги тестов пользователя по категориям.
     *
     * @param connection подключение к БД
     * @param userId идентификатор пользователя
     * @return карта итогов по категориям
     * @throws SQLException если запрос не выполнен
     */
    private Map<String, CategoryProgress> loadCategoryResults(Connection connection, long userId)
            throws SQLException {
        Map<String, CategoryProgress> results = new LinkedHashMap<String, CategoryProgress>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT category, completed_tests, last_correct_answers, last_total_questions, total_points " +
                        "FROM category_results WHERE user_id = ?")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String category = resultSet.getString("category");
                    results.put(category, new CategoryProgress(
                            category,
                            resultSet.getInt("completed_tests"),
                            resultSet.getInt("last_correct_answers"),
                            resultSet.getInt("last_total_questions"),
                            resultSet.getInt("total_points")
                    ));
                }
            }
        }
        return results;
    }

    /**
     * Сохраняет пользователя, его вопросы, прогресс и итоги категорий.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @throws SQLException если сохранение не удалось
     */
    private void save(Connection connection, UserProgress userProgress) throws SQLException {
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            int updatedRows = updateUser(connection, userProgress);
            if (updatedRows == 0) {
                insertUser(connection, userProgress);
            }

            replaceCompletedQuestions(connection, userProgress);
            replaceSessionQuestions(connection, userProgress);
            replaceCategoryResults(connection, userProgress);
            connection.commit();
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /**
     * Обновляет данные пользователя.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @return количество обновленных строк
     * @throws SQLException если запрос не выполнен
     */
    private int updateUser(Connection connection, UserProgress userProgress) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE users SET display_name = ?, total_points = ?, correct_answers = ?, total_answers = ?, " +
                        "selected_category = ?, session_category = ?, session_position = ?, " +
                        "session_correct_answers = ?, session_points = ?, session_finished = ?, hints_used = ?, " +
                        "consecutive_errors = ?, current_question_index = ? WHERE user_id = ?")) {
            fillUserFields(statement, userProgress);
            statement.setLong(14, userProgress.getUserId());
            return statement.executeUpdate();
        }
    }

    /**
     * Добавляет нового пользователя в базу данных.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @throws SQLException если запрос не выполнен
     */
    private void insertUser(Connection connection, UserProgress userProgress) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO users (display_name, total_points, correct_answers, total_answers, " +
                        "selected_category, session_category, session_position, session_correct_answers, " +
                        "session_points, session_finished, hints_used, consecutive_errors, " +
                        "current_question_index, user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            fillUserFields(statement, userProgress);
            statement.setLong(14, userProgress.getUserId());
            statement.executeUpdate();
        }
    }

    /**
     * Заполняет параметры запроса значениями профиля.
     *
     * @param statement запрос
     * @param userProgress прогресс пользователя
     * @throws SQLException если параметры не установлены
     */
    private void fillUserFields(PreparedStatement statement, UserProgress userProgress) throws SQLException {
        statement.setString(1, userProgress.getDisplayName());
        statement.setInt(2, userProgress.getTotalPoints());
        statement.setInt(3, userProgress.getCorrectAnswers());
        statement.setInt(4, userProgress.getTotalAnswers());
        statement.setString(5, userProgress.getSelectedCategory());
        statement.setString(6, userProgress.getSessionCategory());
        statement.setInt(7, userProgress.getSessionPosition());
        statement.setInt(8, userProgress.getSessionCorrectAnswers());
        statement.setInt(9, userProgress.getSessionPoints());
        statement.setInt(10, userProgress.isSessionFinished() ? 1 : 0);
        statement.setInt(11, userProgress.getHintsUsed());
        statement.setInt(12, userProgress.getConsecutiveErrors());
        statement.setInt(13, userProgress.getSessionPosition());
    }

    /**
     * Обновляет список пройденных вопросов пользователя.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @throws SQLException если запрос не выполнен
     */
    private void replaceCompletedQuestions(Connection connection, UserProgress userProgress) throws SQLException {
        try (PreparedStatement deleteStatement = connection.prepareStatement(
                "DELETE FROM completed_questions WHERE user_id = ?")) {
            deleteStatement.setLong(1, userProgress.getUserId());
            deleteStatement.executeUpdate();
        }

        try (PreparedStatement insertStatement = connection.prepareStatement(
                "INSERT INTO completed_questions (user_id, question_index) VALUES (?, ?)")) {
            for (Integer questionIndex : userProgress.getCompletedQuestionIndexes()) {
                insertStatement.setLong(1, userProgress.getUserId());
                insertStatement.setInt(2, questionIndex);
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        }
    }

    /**
     * Обновляет вопросы текущего теста пользователя.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @throws SQLException если запрос не выполнен
     */
    private void replaceSessionQuestions(Connection connection, UserProgress userProgress) throws SQLException {
        try (PreparedStatement deleteStatement = connection.prepareStatement(
                "DELETE FROM session_questions WHERE user_id = ?")) {
            deleteStatement.setLong(1, userProgress.getUserId());
            deleteStatement.executeUpdate();
        }

        try (PreparedStatement insertStatement = connection.prepareStatement(
                "INSERT INTO session_questions (user_id, position, question_id) VALUES (?, ?, ?)")) {
            List<Integer> questionIds = userProgress.getSessionQuestionIds();
            for (int position = 0; position < questionIds.size(); position++) {
                insertStatement.setLong(1, userProgress.getUserId());
                insertStatement.setInt(2, position);
                insertStatement.setInt(3, questionIds.get(position));
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        }
    }

    /**
     * Обновляет итоги тестов пользователя по категориям.
     *
     * @param connection подключение к БД
     * @param userProgress прогресс пользователя
     * @throws SQLException если запрос не выполнен
     */
    private void replaceCategoryResults(Connection connection, UserProgress userProgress) throws SQLException {
        try (PreparedStatement deleteStatement = connection.prepareStatement(
                "DELETE FROM category_results WHERE user_id = ?")) {
            deleteStatement.setLong(1, userProgress.getUserId());
            deleteStatement.executeUpdate();
        }

        try (PreparedStatement insertStatement = connection.prepareStatement(
                "INSERT INTO category_results (user_id, category, completed_tests, last_correct_answers, " +
                        "last_total_questions, total_points) VALUES (?, ?, ?, ?, ?, ?)")) {
            for (CategoryProgress progress : userProgress.getCategoryResults().values()) {
                insertStatement.setLong(1, userProgress.getUserId());
                insertStatement.setString(2, progress.getCategory());
                insertStatement.setInt(3, progress.getCompletedTests());
                insertStatement.setInt(4, progress.getLastCorrectAnswers());
                insertStatement.setInt(5, progress.getLastTotalQuestions());
                insertStatement.setInt(6, progress.getTotalPoints());
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        }
    }
}

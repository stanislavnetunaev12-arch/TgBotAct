import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Класс для хранения прогресса пользователей в базе данных.
 */
public class JdbcUserProgressRepository implements UserProgressRepository {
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
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT user_id, display_name, current_question_index, correct_answers, total_answers FROM users");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                long userId = resultSet.getLong("user_id");
                Set<Integer> completedQuestions = loadCompletedQuestions(connection, userId);
                users.add(new UserProgress(
                        userId,
                        resultSet.getString("display_name"),
                        resultSet.getInt("current_question_index"),
                        resultSet.getInt("correct_answers"),
                        resultSet.getInt("total_answers"),
                        completedQuestions
                ));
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
                "SELECT user_id, display_name, current_question_index, correct_answers, total_answers FROM users WHERE user_id = ?")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                Set<Integer> completedQuestions = loadCompletedQuestions(connection, userId);
                return new UserProgress(
                        resultSet.getLong("user_id"),
                        resultSet.getString("display_name"),
                        resultSet.getInt("current_question_index"),
                        resultSet.getInt("correct_answers"),
                        resultSet.getInt("total_answers"),
                        completedQuestions
                );
            }
        }
    }

    /**
     * Загружает список пройденных вопросов пользователя.
     *
     * @param connection подключение к БД
     * @param userId идентификатор пользователя
     * @return набор индексов вопросов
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
     * Сохраняет пользователя и его пройденные вопросы.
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
                "UPDATE users SET display_name = ?, current_question_index = ?, correct_answers = ?, total_answers = ? WHERE user_id = ?")) {
            statement.setString(1, userProgress.getDisplayName());
            statement.setInt(2, userProgress.getCurrentQuestionIndex());
            statement.setInt(3, userProgress.getCorrectAnswers());
            statement.setInt(4, userProgress.getTotalAnswers());
            statement.setLong(5, userProgress.getUserId());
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
                "INSERT INTO users (user_id, display_name, current_question_index, correct_answers, total_answers) VALUES (?, ?, ?, ?, ?)")) {
            statement.setLong(1, userProgress.getUserId());
            statement.setString(2, userProgress.getDisplayName());
            statement.setInt(3, userProgress.getCurrentQuestionIndex());
            statement.setInt(4, userProgress.getCorrectAnswers());
            statement.setInt(5, userProgress.getTotalAnswers());
            statement.executeUpdate();
        }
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
}

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final DatabaseConfig config;

    public DatabaseManager(DatabaseConfig config) {
        this.config = config;
    }

    public void initialize() {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "user_id BIGINT PRIMARY KEY," +
                    "display_name VARCHAR(255) NOT NULL," +
                    "current_question_index INTEGER NOT NULL," +
                    "correct_answers INTEGER NOT NULL," +
                    "total_answers INTEGER NOT NULL" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS completed_questions (" +
                    "user_id BIGINT NOT NULL," +
                    "question_index INTEGER NOT NULL," +
                    "PRIMARY KEY (user_id, question_index)" +
                    ")");
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось инициализировать БД", exception);
        }
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(config.getJdbcUrl(), config.getProperties());
    }
}

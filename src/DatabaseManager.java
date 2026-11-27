import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Класс для работы с подключением к базе данных.
 */
public class DatabaseManager {
    /**
     * Конфигурация базы данных.
     */
    private final DatabaseConfig config;

    /**
     * Создает менеджер базы данных.
     *
     * @param config конфигурация базы данных
     */
    public DatabaseManager(DatabaseConfig config) {
        this.config = config;
    }

    /**
     * Инициализирует таблицы в базе данных.
     */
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

    /**
     * Открывает новое подключение к базе данных.
     *
     * @return подключение к базе данных
     * @throws SQLException если подключение не удалось
     */
    public Connection openConnection() throws SQLException {
        ensureDriverLoaded();
        return DriverManager.getConnection(config.getJdbcUrl(), config.getProperties());
    }

    /**
     * Загружает JDBC-драйвер для выбранной базы данных.
     */
    private void ensureDriverLoaded() {
        String driverClassName;
        DatabaseDialect dialect = config.getDialect();
        if (dialect == DatabaseDialect.MYSQL) {
            driverClassName = "com.mysql.cj.jdbc.Driver";
        } else if (dialect == DatabaseDialect.POSTGRESQL) {
            driverClassName = "org.postgresql.Driver";
        } else if (dialect == DatabaseDialect.SQLITE) {
            driverClassName = "org.sqlite.JDBC";
        } else {
            throw new IllegalStateException("Неизвестный тип БД: " + config.getDialect());
        }

        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Не найден JDBC-драйвер: " + driverClassName, exception);
        }
    }
}

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Класс для работы с подключением к базе данных и схемой хранения.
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
     * Инициализирует таблицы в базе данных и добавляет недостающие колонки.
     */
    public void initialize() {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "user_id BIGINT PRIMARY KEY," +
                    "display_name VARCHAR(255) NOT NULL," +
                    "current_question_index INTEGER NOT NULL," +
                    "correct_answers INTEGER NOT NULL," +
                    "total_answers INTEGER NOT NULL," +
                    "total_points INTEGER NOT NULL DEFAULT 0," +
                    "selected_category VARCHAR(255) NOT NULL DEFAULT 'Случайный микс'," +
                    "session_category VARCHAR(255) NOT NULL DEFAULT ''," +
                    "session_position INTEGER NOT NULL DEFAULT 0," +
                    "session_correct_answers INTEGER NOT NULL DEFAULT 0," +
                    "session_points INTEGER NOT NULL DEFAULT 0," +
                    "session_finished INTEGER NOT NULL DEFAULT 0," +
                    "hints_used INTEGER NOT NULL DEFAULT 0," +
                    "consecutive_errors INTEGER NOT NULL DEFAULT 0" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS completed_questions (" +
                    "user_id BIGINT NOT NULL," +
                    "question_index INTEGER NOT NULL," +
                    "PRIMARY KEY (user_id, question_index)" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS session_questions (" +
                    "user_id BIGINT NOT NULL," +
                    "position INTEGER NOT NULL," +
                    "question_id INTEGER NOT NULL," +
                    "PRIMARY KEY (user_id, position)" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS category_results (" +
                    "user_id BIGINT NOT NULL," +
                    "category VARCHAR(255) NOT NULL," +
                    "completed_tests INTEGER NOT NULL," +
                    "last_correct_answers INTEGER NOT NULL," +
                    "last_total_questions INTEGER NOT NULL," +
                    "total_points INTEGER NOT NULL," +
                    "PRIMARY KEY (user_id, category)" +
                    ")");

            addColumnIfMissing(connection, "users", "total_points", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "selected_category",
                    "VARCHAR(255) NOT NULL DEFAULT 'Случайный микс'");
            addColumnIfMissing(connection, "users", "session_category", "VARCHAR(255) NOT NULL DEFAULT ''");
            addColumnIfMissing(connection, "users", "session_position", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "session_correct_answers", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "session_points", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "session_finished", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "hints_used", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "users", "consecutive_errors", "INTEGER NOT NULL DEFAULT 0");
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось инициализировать БД", exception);
        }
    }

    /**
     * Добавляет колонку в таблицу, если ее еще нет.
     *
     * @param connection подключение к БД
     * @param tableName имя таблицы
     * @param columnName имя колонки
     * @param definition описание колонки
     * @throws SQLException если изменение схемы не удалось
     */
    private void addColumnIfMissing(Connection connection, String tableName, String columnName,
                                    String definition) throws SQLException {
        if (columnExists(connection, tableName, columnName)) {
            return;
        }

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + definition);
        }
    }

    /**
     * Проверяет наличие колонки в таблице.
     *
     * @param connection подключение к БД
     * @param tableName имя таблицы
     * @param columnName имя колонки
     * @return true, если колонка существует
     * @throws SQLException если метаданные недоступны
     */
    private boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(null, null, "%", "%")) {
            while (columns.next()) {
                String existingTable = columns.getString("TABLE_NAME");
                String existingColumn = columns.getString("COLUMN_NAME");
                if (tableName.equalsIgnoreCase(existingTable) && columnName.equalsIgnoreCase(existingColumn)) {
                    return true;
                }
            }
        }
        return false;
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

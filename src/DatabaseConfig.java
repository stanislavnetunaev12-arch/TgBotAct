import java.util.Properties;

/**
 * Класс с настройками подключения к базе данных.
 */
public class DatabaseConfig {
    /**
     * Тип базы данных.
     */
    private final DatabaseDialect dialect;

    /**
     * JDBC-строка подключения.
     */
    private final String jdbcUrl;

    /**
     * Дополнительные свойства подключения.
     */
    private final Properties properties;

    /**
     * Создает конфигурацию базы данных.
     *
     * @param dialect тип базы данных
     * @param jdbcUrl JDBC-строка подключения
     * @param properties свойства подключения
     */
    public DatabaseConfig(DatabaseDialect dialect, String jdbcUrl, Properties properties) {
        this.dialect = dialect;
        this.jdbcUrl = jdbcUrl;
        this.properties = properties;
    }

    /**
     * Возвращает тип базы данных.
     *
     * @return тип базы данных
     */
    public DatabaseDialect getDialect() {
        return dialect;
    }

    /**
     * Возвращает JDBC-строку подключения.
     *
     * @return JDBC-строка
     */
    public String getJdbcUrl() {
        return jdbcUrl;
    }

    /**
     * Возвращает свойства подключения.
     *
     * @return свойства подключения
     */
    public Properties getProperties() {
        return properties;
    }
}

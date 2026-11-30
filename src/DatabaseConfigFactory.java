import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Класс для создания конфигурации базы данных из окружения.
 */
public class DatabaseConfigFactory {
    /**
     * Загрузчик переменных окружения.
     */
    private final EnvLoader envLoader;

    /**
     * Создает фабрику конфигурации базы данных.
     *
     * @param envLoader загрузчик переменных окружения
     */
    public DatabaseConfigFactory(EnvLoader envLoader) {
        this.envLoader = envLoader;
    }

    /**
     * Создает конфигурацию базы данных из переменных окружения.
     *
     * @return конфигурация базы данных
     */
    public DatabaseConfig createFromEnvironment() {
        String rawValue = firstNonBlank(
                envLoader.get("DATABASE_URL"),
                envLoader.get("MYSQL_URL"),
                envLoader.get("MYSQL_PUBLIC_URL")
        );

        if (rawValue == null) {
            return createSqliteDefault();
        }

        String normalized = rawValue.trim();
        if (normalized.startsWith("jdbc:sqlite:")) {
            return new DatabaseConfig(DatabaseDialect.SQLITE, normalized, new Properties());
        }

        if (normalized.startsWith("jdbc:postgresql:")) {
            return new DatabaseConfig(DatabaseDialect.POSTGRESQL, normalized, new Properties());
        }

        if (normalized.startsWith("postgres://") || normalized.startsWith("postgresql://")) {
            return createFromPostgresUri(normalized);
        }

        if (normalized.startsWith("jdbc:mysql:")) {
            return createFromMysqlJdbcUrl(normalized);
        }

        if (normalized.startsWith("mysql://")) {
            return createFromMysqlUri(normalized);
        }

        throw new IllegalArgumentException("Неподдерживаемый DATABASE_URL или MYSQL_URL: " + normalized);
    }

    /**
     * Создает конфигурацию SQLite по умолчанию.
     *
     * @return конфигурация SQLite
     */
    private DatabaseConfig createSqliteDefault() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception exception) {
            throw new IllegalStateException("Не удалось создать папку data", exception);
        }

        return new DatabaseConfig(DatabaseDialect.SQLITE, "jdbc:sqlite:data/bot_new.db", new Properties());
    }

    /**
     * Создает конфигурацию PostgreSQL из URI.
     *
     * @param rawValue исходный URI
     * @return конфигурация PostgreSQL
     */
    private DatabaseConfig createFromPostgresUri(String rawValue) {
        try {
            URI uri = new URI(rawValue);
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String database = uri.getPath() == null ? "" : uri.getPath();
            String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + database;

            String query = uri.getRawQuery();
            if (query != null && !query.isEmpty()) {
                jdbcUrl += "?" + query;
            }

            Properties properties = new Properties();
            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isEmpty()) {
                String[] parts = userInfo.split(":", 2);
                properties.setProperty("user", decode(parts[0]));
                if (parts.length > 1) {
                    properties.setProperty("password", decode(parts[1]));
                }
            }

            properties.putIfAbsent("sslmode", "require");
            return new DatabaseConfig(DatabaseDialect.POSTGRESQL, jdbcUrl, properties);
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("Некорректный PostgreSQL URL", exception);
        }
    }

    /**
     * Создает конфигурацию MySQL из JDBC-строки.
     *
     * @param rawValue JDBC-строка
     * @return конфигурация MySQL
     */
    private DatabaseConfig createFromMysqlJdbcUrl(String rawValue) {
        String jdbcUrl = appendMysqlDefaults(rawValue);
        Properties properties = new Properties();
        properties.putIfAbsent("useUnicode", "true");
        properties.putIfAbsent("characterEncoding", "UTF-8");
        properties.putIfAbsent("serverTimezone", "UTC");
        return new DatabaseConfig(DatabaseDialect.MYSQL, jdbcUrl, properties);
    }

    /**
     * Создает конфигурацию MySQL из URI.
     *
     * @param rawValue исходный URI
     * @return конфигурация MySQL
     */
    private DatabaseConfig createFromMysqlUri(String rawValue) {
        try {
            URI uri = new URI(rawValue);
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 3306;
            String database = uri.getPath() == null ? "" : uri.getPath();
            String jdbcUrl = "jdbc:mysql://" + host + ":" + port + database;

            String query = uri.getRawQuery();
            if (query != null && !query.isEmpty()) {
                jdbcUrl += "?" + query;
            }
            jdbcUrl = appendMysqlDefaults(jdbcUrl);

            Properties properties = new Properties();
            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isEmpty()) {
                String[] parts = userInfo.split(":", 2);
                properties.setProperty("user", decode(parts[0]));
                if (parts.length > 1) {
                    properties.setProperty("password", decode(parts[1]));
                }
            }

            properties.putIfAbsent("useUnicode", "true");
            properties.putIfAbsent("characterEncoding", "UTF-8");
            properties.putIfAbsent("serverTimezone", "UTC");
            return new DatabaseConfig(DatabaseDialect.MYSQL, jdbcUrl, properties);
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("Некорректный MySQL URL", exception);
        }
    }

    /**
     * Добавляет параметры MySQL по умолчанию.
     *
     * @param jdbcUrl исходная JDBC-строка
     * @return JDBC-строка с параметрами
     */
    private String appendMysqlDefaults(String jdbcUrl) {
        String separator = jdbcUrl.contains("?") ? "&" : "?";
        String result = jdbcUrl;
        if (!result.contains("useUnicode=")) {
            result += separator + "useUnicode=true";
            separator = "&";
        }
        if (!result.contains("characterEncoding=")) {
            result += separator + "characterEncoding=UTF-8";
            separator = "&";
        }
        if (!result.contains("serverTimezone=")) {
            result += separator + "serverTimezone=UTC";
        }
        return result;
    }

    /**
     * Возвращает первое непустое значение.
     *
     * @param values список значений
     * @return первое непустое значение или null
     */
    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    /**
     * Декодирует значение из URL.
     *
     * @param value закодированное значение
     * @return декодированное значение
     */
    private String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException exception) {
            throw new IllegalStateException("Не удалось декодировать URL базы данных", exception);
        }
    }
}

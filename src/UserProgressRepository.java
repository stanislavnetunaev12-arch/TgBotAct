import java.util.List;

/**
 * Интерфейс для работы с хранилищем прогресса пользователей.
 */
public interface UserProgressRepository {
    /**
     * Находит пользователя или создает нового.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @return прогресс пользователя
     */
    UserProgress findOrCreate(long userId, String displayName);

    /**
     * Сохраняет прогресс пользователя.
     *
     * @param userProgress прогресс пользователя
     */
    void save(UserProgress userProgress);

    /**
     * Возвращает список всех пользователей.
     *
     * @return список прогресса пользователей
     */
    List<UserProgress> findAll();
}

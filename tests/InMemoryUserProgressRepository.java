import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Тестовая реализация репозитория прогресса пользователей в памяти.
 *
 * <p>Позволяет запускать модульные тесты без базы данных, файлов и доступа в сеть.</p>
 */
public class InMemoryUserProgressRepository implements UserProgressRepository {
    /**
     * Прогресс пользователей, ключ — идентификатор пользователя.
     */
    private final Map<Long, UserProgress> users = new LinkedHashMap<Long, UserProgress>();

    /**
     * Находит пользователя по идентификатору или создаёт нового.
     *
     * @param userId идентификатор пользователя
     * @param displayName имя пользователя
     * @return прогресс пользователя
     */
    @Override
    public UserProgress findOrCreate(long userId, String displayName) {
        UserProgress existing = users.get(userId);
        if (existing != null) {
            existing.updateDisplayName(displayName);
            return existing;
        }

        UserProgress created = new UserProgress(userId, displayName);
        users.put(userId, created);
        return created;
    }

    /**
     * Сохраняет прогресс пользователя.
     *
     * @param userProgress прогресс пользователя
     */
    @Override
    public void save(UserProgress userProgress) {
        users.put(userProgress.getUserId(), userProgress);
    }

    /**
     * Возвращает всех пользователей в порядке добавления.
     *
     * @return список прогресса пользователей
     */
    @Override
    public List<UserProgress> findAll() {
        return new ArrayList<UserProgress>(users.values());
    }

    /**
     * Удаляет всех пользователей.
     */
    public void clear() {
        users.clear();
    }
}

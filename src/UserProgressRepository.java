import java.util.List;

public interface UserProgressRepository {
    UserProgress findOrCreate(long userId, String displayName);

    void save(UserProgress userProgress);

    List<UserProgress> findAll();
}

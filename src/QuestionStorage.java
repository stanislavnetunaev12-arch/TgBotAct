import java.util.ArrayList;
import java.util.List;

/**
 * Класс для хранения списка загадок.
 */
public class QuestionStorage {
    /**
     * Список загадок.
     */
    private final List<Question> questions;

    /**
     * Создает хранилище и заполняет его загадками.
     */
    public QuestionStorage() {
        questions = new ArrayList<Question>();
        initializeQuestions();
    }

    /**
     * Добавляет базовые загадки в список.
     */
    private void initializeQuestions() {
        questions.add(new Question("Что идет без ног?", "время"));
        questions.add(new Question("Что можно сломать, даже если не трогать?", "молчание"));
        questions.add(new Question("Чем больше берешь, тем больше становится. Что это?", "яма"));
        questions.add(new Question("Висит груша - нельзя скушать. Что это?", "лампочка"));
        questions.add(new Question("Зимой и летом одним цветом. Что это?", "ель"));
    }

    /**
     * Возвращает загадку по индексу.
     *
     * @param index индекс загадки
     * @return загадка или null, если индекс неверный
     */
    public Question getQuestion(int index) {
        if (index >= 0 && index < questions.size()) {
            return questions.get(index);
        }
        return null;
    }

    /**
     * Возвращает количество загадок.
     *
     * @return количество загадок
     */
    public int getQuestionsCount() {
        return questions.size();
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Класс для хранения банка загадок и выборки вопросов для теста.
 */
public class QuestionStorage {
    /**
     * Название системной категории со случайной выборкой.
     */
    public static final String RANDOM_MIX_CATEGORY = "Случайный микс";

    /**
     * Размер одного теста.
     */
    public static final int TEST_SIZE = 5;

    /**
     * Список загадок в порядке загрузки.
     */
    private final List<Question> questions;

    /**
     * Загадки по идентификатору.
     */
    private final Map<Integer, Question> questionsById;

    /**
     * Тематические категории в порядке появления в банке.
     */
    private final List<String> categories;

    /**
     * Создает хранилище и заполняет его базовым набором загадок.
     */
    public QuestionStorage() {
        this.questions = new ArrayList<Question>();
        this.questionsById = new LinkedHashMap<Integer, Question>();
        this.categories = new ArrayList<String>();
        addDefaultQuestions();
        initializeIndexes();
    }

    /**
     * Создает хранилище на основе готового списка загадок.
     *
     * @param questions список загадок
     */
    public QuestionStorage(List<Question> questions) {
        this.questions = new ArrayList<Question>(questions);
        this.questionsById = new LinkedHashMap<Integer, Question>();
        this.categories = new ArrayList<String>();
        initializeIndexes();
    }

    /**
     * Добавляет базовый набор загадок.
     */
    private void addDefaultQuestions() {
        questions.add(new Question(1, "Что идет без ног?", "время", "Логика",
                "Это то, что нельзя остановить."));
        questions.add(new Question(2, "Что можно сломать, даже если не трогать?", "молчание", "Логика",
                "Это отсутствие звука, которое можно нарушить."));
        questions.add(new Question(3, "Чем больше берешь, тем больше становится. Что это?", "яма", "Логика",
                "Это углубление в земле."));
        questions.add(new Question(4, "Висит груша - нельзя скушать. Что это?", "лампочка", "Логика",
                "Она висит под потолком и светит."));
        questions.add(new Question(5, "Зимой и летом одним цветом. Что это?", "ель", "Логика",
                "Это вечнозеленое дерево."));

        questions.add(new Question(6, "Антоним слова «день»?", "ночь", "Слова",
                "Это тёмное время суток."));
        questions.add(new Question(7, "Сколько букв в слове «дом»?", "три", "Слова",
                "Это число меньше четырёх."));
        questions.add(new Question(8, "Как называется часть речи, обозначающая действие?", "глагол", "Слова",
                "Отвечает на вопросы «что делать?» и «что сделать?»."));
        questions.add(new Question(9, "Какое слово получится, если к «пар» добавить «ход»?", "пароход", "Слова",
                "Это судно, которое движется по воде."));
        questions.add(new Question(10, "Антоним слова «холодный»?", "горячий", "Слова",
                "Так описывают температуру кипятка."));

        questions.add(new Question(11,
                "Какой протокол работает поверх UDP и используется в HTTP/3?", "quic", "IT",
                "Название состоит из четырёх латинских букв."));
        questions.add(new Question(12,
                "Какой порт по умолчанию используется для HTTPS?", "443", "IT",
                "Номер порта находится между 400 и 500."));
        questions.add(new Question(13,
                "Что означает буква 'I' в аббревиатуре ACID?", "изоляция", "IT",
                "Это свойство транзакций, отвечающее за их независимость."));
        questions.add(new Question(14,
                "Как называется формат обмена данными, основанный на парах ключ-значение и массивах, " +
                        "ставший альтернативой XML?", "json", "IT",
                "Название — аббревиатура из четырёх латинских букв."));
        questions.add(new Question(15,
                "Как называется минимальная единица измерения информации в двоичной системе?", "бит", "IT",
                "Он может принимать значение 0 или 1."));
    }

    /**
     * Строит индексы загадок и категорий.
     */
    private void initializeIndexes() {
        Set<String> categoryNames = new LinkedHashSet<String>();
        for (Question question : questions) {
            if (questionsById.containsKey(question.getId())) {
                throw new IllegalArgumentException("Повторяющийся идентификатор загадки: " + question.getId());
            }
            questionsById.put(question.getId(), question);
            categoryNames.add(question.getCategory());
        }
        categories.addAll(categoryNames);
    }

    /**
     * Возвращает загадку по позиции в банке.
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
     * Возвращает загадку по идентификатору.
     *
     * @param id идентификатор загадки
     * @return загадка или null, если загадка не найдена
     */
    public Question getQuestionById(int id) {
        return questionsById.get(id);
    }

    /**
     * Возвращает количество загадок в банке.
     *
     * @return количество загадок
     */
    public int getQuestionsCount() {
        return questions.size();
    }

    /**
     * Возвращает тематические категории без системной категории.
     *
     * @return список категорий
     */
    public List<String> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    /**
     * Возвращает загадки выбранной категории.
     *
     * @param category название категории
     * @return список загадок категории
     */
    public List<Question> getQuestionsByCategory(String category) {
        List<Question> result = new ArrayList<Question>();
        for (Question question : questions) {
            if (question.getCategory().equalsIgnoreCase(category)) {
                result.add(question);
            }
        }
        return result;
    }

    /**
     * Возвращает количество вопросов для категории с учетом размера теста.
     *
     * @param category название категории
     * @return количество вопросов в тесте
     */
    public int getTestSizeForCategory(String category) {
        if (RANDOM_MIX_CATEGORY.equalsIgnoreCase(category)) {
            return Math.min(TEST_SIZE, questions.size());
        }
        return Math.min(TEST_SIZE, getQuestionsByCategory(category).size());
    }

    /**
     * Формирует список идентификаторов вопросов для нового теста.
     *
     * @param category название категории
     * @param random генератор случайных чисел
     * @return идентификаторы вопросов в порядке прохождения
     */
    public List<Integer> createTestQuestionIds(String category, Random random) {
        List<Integer> questionIds = new ArrayList<Integer>();

        if (RANDOM_MIX_CATEGORY.equalsIgnoreCase(category)) {
            List<Integer> allIds = new ArrayList<Integer>(questionsById.keySet());
            if (categories.size() > 1) {
                Collections.shuffle(allIds, random);
            }
            int size = Math.min(TEST_SIZE, allIds.size());
            questionIds.addAll(allIds.subList(0, size));
            return questionIds;
        }

        for (Question question : getQuestionsByCategory(category)) {
            questionIds.add(question.getId());
            if (questionIds.size() >= TEST_SIZE) {
                break;
            }
        }
        return questionIds;
    }
}

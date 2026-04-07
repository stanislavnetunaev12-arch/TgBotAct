import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class UserProgress {
    private final long userId;
    private final Set<Integer> completedQuestions;
    private String displayName;
    private int currentQuestionIndex;
    private int correctAnswers;
    private int totalAnswers;

    public UserProgress(long userId, String displayName) {
        this(userId, displayName, 0, 0, 0, new HashSet<>());
    }

    public UserProgress(long userId, String displayName, int currentQuestionIndex, int correctAnswers, int totalAnswers,
                        Set<Integer> completedQuestions) {
        this.userId = userId;
        this.displayName = displayName == null || displayName.trim().isEmpty() ? "Игрок" : displayName.trim();
        this.currentQuestionIndex = currentQuestionIndex;
        this.correctAnswers = correctAnswers;
        this.totalAnswers = totalAnswers;
        this.completedQuestions = new HashSet<>(completedQuestions);
    }

    public long getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void updateDisplayName(String displayName) {
        if (displayName != null && !displayName.trim().isEmpty()) {
            this.displayName = displayName.trim();
        }
    }

    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    public void advanceQuestion(int questionsCount) {
        currentQuestionIndex++;
        if (currentQuestionIndex >= questionsCount) {
            currentQuestionIndex = 0;
        }
    }

    public void recordAnswer(boolean isCorrect, int questionIndex) {
        totalAnswers++;
        completedQuestions.add(questionIndex);
        if (isCorrect) {
            correctAnswers++;
        }
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getCompletedQuestionsCount() {
        return completedQuestions.size();
    }

    public int getTotalAnswers() {
        return totalAnswers;
    }

    public int getRating() {
        if (totalAnswers == 0) {
            return 0;
        }
        return (correctAnswers * 100) / totalAnswers;
    }

    public Set<Integer> getCompletedQuestionIndexes() {
        return Collections.unmodifiableSet(completedQuestions);
    }
}

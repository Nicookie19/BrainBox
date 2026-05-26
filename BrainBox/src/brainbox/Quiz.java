package brainbox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Quiz {
    private final String title;
    private final String description;
    private final Difficulty difficulty;
    private final List<Question> questions = new ArrayList<>();
    private final List<String> keywords = new ArrayList<>();

    public Quiz(String title, String description, Difficulty difficulty) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public List<String> getKeywords() {
        return new ArrayList<>(keywords);
    }

    public void addKeyword(String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            keywords.add(keyword.trim().toLowerCase());
        }
    }

    public List<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("description", description);
        map.put("difficulty", difficulty.name());
        map.put("questions", questions.stream().map(Question::toMap).toList());
        map.put("keywords", keywords);
        return map;
    }

    public static Quiz fromMap(Map<?, ?> map) {
        String title = getString(map, "title", "Untitled Quiz");
        String description = getString(map, "description", "");
        Difficulty difficulty = Difficulty.fromString(getString(map, "difficulty", "EASY"));
        Quiz quiz = new Quiz(title, description, difficulty);
        Object questionList = map.get("questions");
        if (questionList instanceof List<?>) {
            for (Object item : (List<?>) questionList) {
                if (item instanceof Map<?, ?> questionMap) {
                    quiz.addQuestion(Question.fromMap(questionMap));
                }
            }
        }
        Object kw = map.get("keywords");
        if (kw instanceof List<?>) {
            for (Object k : (List<?>) kw) {
                if (k instanceof String) {
                    quiz.keywords.add(((String) k).trim().toLowerCase());
                }
            }
        }
        return quiz;
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    @Override
    public String toString() {
        return title + " [" + difficulty.displayName() + "]";
    }
}

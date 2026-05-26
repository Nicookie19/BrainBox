package brainbox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Question {
    private final String prompt;
    private final QuestionType type;
    private final List<String> options;
    private final String correctAnswer;

    public Question(String prompt, QuestionType type, List<String> options, String correctAnswer) {
        this.prompt = prompt;
        this.type = type;
        this.options = options == null ? new ArrayList<>() : new ArrayList<>(options);
        this.correctAnswer = correctAnswer == null ? "" : correctAnswer;
    }

    public String getPrompt() {
        return prompt;
    }

    public QuestionType getType() {
        return type;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public boolean matches(String answer) {
        if (answer == null) {
            return false;
        }
        return correctAnswer.equalsIgnoreCase(answer.trim());
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("prompt", prompt);
        map.put("type", type.name());
        map.put("options", options);
        map.put("correctAnswer", correctAnswer);
        return map;
    }

    public static Question fromMap(Map<?, ?> map) {
        String prompt = getString(map, "prompt", "");
        QuestionType type = QuestionType.fromString(getString(map, "type", "IDENTIFICATION"));
        List<String> options = new ArrayList<>();
        Object optionsValue = map.get("options");
        if (optionsValue instanceof List<?>) {
            for (Object o : (List<?>) optionsValue) {
                if (o instanceof String s) {
                    options.add(s);
                }
            }
        }
        String correctAnswer = getString(map, "correctAnswer", "");
        return new Question(prompt, type, options, correctAnswer);
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    @Override
    public String toString() {
        return prompt;
    }
}

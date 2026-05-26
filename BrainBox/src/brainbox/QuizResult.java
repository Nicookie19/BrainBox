package brainbox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizResult {
    private final String quizTitle;
    private final String username;
    private final int score;
    private final String timestamp;
    private final List<Map<String, String>> answerDetails = new ArrayList<>();
    private transient User user;

    public QuizResult(String quizTitle, String username, int score) {
        this(quizTitle, username, score, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    public QuizResult(String quizTitle, String username, int score, String timestamp) {
        this.quizTitle = quizTitle;
        this.username = username;
        this.score = score;
        this.timestamp = timestamp;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public List<Map<String, String>> getAnswerDetails() {
        return new ArrayList<>(answerDetails);
    }

    public void addAnswerDetail(String prompt, String userAnswer, String correctAnswer, boolean correct) {
        Map<String, String> detail = new HashMap<>();
        detail.put("prompt", prompt == null ? "" : prompt);
        detail.put("userAnswer", userAnswer == null || userAnswer.isBlank() ? "(blank)" : userAnswer);
        detail.put("correctAnswer", correctAnswer == null ? "" : correctAnswer);
        detail.put("correct", Boolean.toString(correct));
        answerDetails.add(detail);
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("quizTitle", quizTitle);
        map.put("username", username);
        map.put("score", score);
        map.put("timestamp", timestamp);
        map.put("answerDetails", answerDetails);
        return map;
    }

    public static QuizResult fromMap(Map<?, ?> map) {
        String quizTitle = getString(map, "quizTitle", "Unknown Quiz");
        String username = getString(map, "username", "guest");
        int score = getInt(map, "score", 0);
        String timestamp = getString(map, "timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        QuizResult result = new QuizResult(quizTitle, username, score, timestamp);
        Object details = map.get("answerDetails");
        if (details instanceof List<?>) {
            for (Object item : (List<?>) details) {
                if (item instanceof Map<?, ?> detailMap) {
                    result.addAnswerDetail(
                            getString(detailMap, "prompt", ""),
                            getString(detailMap, "userAnswer", "(blank)"),
                            getString(detailMap, "correctAnswer", ""),
                            Boolean.parseBoolean(getString(detailMap, "correct", "false")));
                }
            }
        }
        return result;
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    private static int getInt(Map<?, ?> map, String key, int defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }

    @Override
    public String toString() {
        return username + " - " + quizTitle + " : " + score + " pts (" + timestamp + ")";
    }
}

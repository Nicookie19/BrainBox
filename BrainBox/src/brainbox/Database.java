package brainbox;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {
    private static final Path DATA_DIR = Paths.get("BrainBoxData");
    private static final Path DATA_FILE = DATA_DIR.resolve("brainbox_data.json");
    private static Database instance;

    private final List<User> users = new ArrayList<>();
    private final List<Quiz> quizzes = new ArrayList<>();
    private final List<QuizResult> results = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();
    private Difficulty preferredDifficulty = Difficulty.EASY;

    private Database() {
        loadData();
    }

    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Quiz> getQuizzes() {
        return quizzes;
    }

    public List<QuizResult> getResults() {
        return results;
    }

    public void loadData() {
        try {
            if (!Files.exists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
            if (!Files.exists(DATA_FILE)) {
                createDefaultData();
                saveData();
                return;
            }
            String raw = Files.readString(DATA_FILE, StandardCharsets.UTF_8);
            if (raw.isBlank()) {
                createDefaultData();
                saveData();
                return;
            }
            Object parsed = JsonData.parse(raw);
            if (!(parsed instanceof Map)) {
                createDefaultData();
                saveData();
                return;
            }
            Map<?, ?> root = (Map<?, ?>) parsed;
            parseUsers(root);
            parseQuizzes(root);
            parseResults(root);
            parseMessages(root);
            parsePreferredDifficulty(root);
            if (users.isEmpty()) {
                createDefaultData();
                saveData();
            }
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
            createDefaultData();
            saveData();
        }
    }

    private void parseMessages(Map<?, ?> root) {
        messages.clear();
        Object stored = root.get("messages");
        if (!(stored instanceof List)) return;
        for (Object item : (List<?>) stored) {
            if (item instanceof Map<?, ?> m) {
                messages.add(Message.fromMap(m));
            }
        }
    }

    private void parseUsers(Map<?, ?> root) {
        users.clear();
        Object storedUsers = root.get("users");
        if (!(storedUsers instanceof List)) {
            return;
        }
        for (Object item : (List<?>) storedUsers) {
            if (item instanceof Map<?, ?>) {
                users.add(User.fromMap((Map<?, ?>) item));
            }
        }
    }

    private void parseQuizzes(Map<?, ?> root) {
        quizzes.clear();
        Object storedQuizzes = root.get("quizzes");
        if (!(storedQuizzes instanceof List)) {
            return;
        }
        for (Object item : (List<?>) storedQuizzes) {
            if (item instanceof Map<?, ?>) {
                quizzes.add(Quiz.fromMap((Map<?, ?>) item));
            }
        }
    }

    private void parseResults(Map<?, ?> root) {
        results.clear();
        Object storedResults = root.get("results");
        if (!(storedResults instanceof List)) {
            return;
        }
        for (Object item : (List<?>) storedResults) {
            if (item instanceof Map<?, ?>) {
                results.add(QuizResult.fromMap((Map<?, ?>) item));
            }
        }
    }

    private void parsePreferredDifficulty(Map<?, ?> root) {
        String value = getString(root, "preferredDifficulty", Difficulty.EASY.name());
        preferredDifficulty = Difficulty.fromString(value);
    }

    private void createDefaultData() {
        users.clear();
        quizzes.clear();
        results.clear();
        users.add(new User("brainmaster", "admin123", Role.BRAINMASTER));
        users.add(new User("student", "student123", Role.BRAINNER));
        Quiz sample = new Quiz("Java Fundamentals", "Five introductory Java questions", Difficulty.EASY);
        sample.addQuestion(new Question("What is the keyword to define a class in Java?", QuestionType.IDENTIFICATION, null, "class"));
        sample.addQuestion(new Question("Which data type holds a true or false value?", QuestionType.MULTIPLE_CHOICE, List.of("int", "boolean", "String", "double"), "boolean"));
        sample.addQuestion(new Question("What method signature starts every Java application?", QuestionType.IDENTIFICATION, null, "public static void main(String[] args)"));
        quizzes.add(sample);
    }

    public void saveData() {
        try {
            Map<String, Object> root = new HashMap<>();
            root.put("users", users.stream().map(User::toMap).toList());
            root.put("quizzes", quizzes.stream().map(Quiz::toMap).toList());
            root.put("results", results.stream().map(QuizResult::toMap).toList());
            root.put("messages", messages.stream().map(Message::toMap).toList());
            root.put("preferredDifficulty", preferredDifficulty.name());
            String json = JsonData.toJsonString(root);
            Files.writeString(DATA_FILE, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    public User authenticate(String username, String password, Role role) {
        for (User user : users) {
            if (!user.isActive()) {
                continue;
            }
            if (user.getUsername().equalsIgnoreCase(username)
                    && user.getPassword().equals(password)
                    && user.getRole() == role) {
                return user;
            }
        }
        return null;
    }

    public boolean userExists(String username) {
        return users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }

    public void addUser(User user) {
        users.add(user);
        saveData();
    }

    public void deleteUser(User user) {
        users.remove(user);
        saveData();
    }

    public void addQuiz(Quiz quiz) {
        quizzes.add(quiz);
        saveData();
    }

    public void updateQuiz(Quiz originalQuiz, Quiz updatedQuiz) {
        int index = quizzes.indexOf(originalQuiz);
        if (index >= 0) {
            quizzes.set(index, updatedQuiz);
        } else {
            quizzes.add(updatedQuiz);
        }
        saveData();
    }

    public void deleteQuiz(Quiz quiz) {
        quizzes.remove(quiz);
        saveData();
    }

    public void addMessage(Message message) {
        messages.add(message);
        saveData();
    }

    public List<Message> getMessagesForUser(String username) {
        List<Message> filtered = new ArrayList<>();
        for (Message m : messages) {
            if (m.getToUser().equalsIgnoreCase(username) || m.getFromUser().equalsIgnoreCase(username)) {
                filtered.add(m);
            }
        }
        return filtered;
    }

    public List<Message> getAllMessages() { return new ArrayList<>(messages); }

    public void saveResult(QuizResult result) {
        results.add(result);
        if (result.getUser() != null && result.getUser().getRole() != Role.GUEST) {
            result.getUser().addScore(result.getScore());
        }
        saveData();
    }

    public List<QuizResult> getResultsForUser(String username) {
        List<QuizResult> filtered = new ArrayList<>();
        for (QuizResult result : results) {
            if (result.getUsername().equalsIgnoreCase(username)) {
                filtered.add(result);
            }
        }
        return filtered;
    }

    public Difficulty getPreferredDifficulty() {
        return preferredDifficulty;
    }

    public void setPreferredDifficulty(Difficulty preferredDifficulty) {
        this.preferredDifficulty = preferredDifficulty;
        saveData();
    }

    public List<QuizResult> getLeaderboard() {
        return results.stream().sorted((a, b) -> Integer.compare(b.getScore(), a.getScore())).toList();
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }
}

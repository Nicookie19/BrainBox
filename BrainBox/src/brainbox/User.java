package brainbox;

import java.util.HashMap;
import java.util.Map;

public class User {
    private final String username;
    private final String password;
    private final Role role;
    private int totalScore;
    private boolean active;

    public User(String username, String password, Role role) {
        this(username, password, role, true);
    }

    public User(String username, String password, Role role, boolean active) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.totalScore = 0;
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void addScore(int score) {
        this.totalScore += score;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("username", username);
        map.put("password", password);
        map.put("role", role.name());
        map.put("totalScore", totalScore);
        map.put("active", active);
        return map;
    }

    public static User fromMap(Map<?, ?> map) {
        String username = getString(map, "username", "unknown");
        String password = getString(map, "password", "");
        Role role = Role.fromString(getString(map, "role", "brainner"));
        boolean active = true;
        Object activeValue = map.get("active");
        if (activeValue instanceof Boolean) {
            active = (Boolean) activeValue;
        }
        User user = new User(username, password, role, active);
        Object score = map.get("totalScore");
        if (score instanceof Number) {
            user.totalScore = ((Number) score).intValue();
        }
        return user;
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    @Override
    public String toString() {
        return username + " (" + role.displayName() + ")";
    }
}

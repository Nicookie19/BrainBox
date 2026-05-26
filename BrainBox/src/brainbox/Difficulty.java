package brainbox;

public enum Difficulty {
    EASY("Easy"),
    MODERATE("Moderate"),
    HARD("Hard");

    private final String displayName;

    Difficulty(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static Difficulty fromString(String text) {
        if (text == null) {
            return EASY;
        }
        return switch (text.toLowerCase()) {
            case "easy" -> EASY;
            case "moderate" -> MODERATE;
            case "hard" -> HARD;
            default -> EASY;
        };
    }
}

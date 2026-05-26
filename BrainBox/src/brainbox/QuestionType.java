package brainbox;

public enum QuestionType {
    IDENTIFICATION("Identification"),
    MULTIPLE_CHOICE("Multiple Choice");

    private final String displayName;

    QuestionType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static QuestionType fromString(String text) {
        if (text == null) {
            return IDENTIFICATION;
        }
        return switch (text.toLowerCase()) {
            case "multiple choice", "multiple_choice", "multiple-choice" -> MULTIPLE_CHOICE;
            default -> IDENTIFICATION;
        };
    }
}

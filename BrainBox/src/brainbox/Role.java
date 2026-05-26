package brainbox;

public enum Role {
    BRAINMASTER("Brainmaster"),
    BRAINNER("Braineer"),
    GUEST("Guest");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        if (text == null) {
            return BRAINNER;
        }
        return switch (text.toLowerCase()) {
            case "brainmaster", "brain master" -> BRAINMASTER;
            case "guest" -> GUEST;
            default -> BRAINNER;
        };
    }
}

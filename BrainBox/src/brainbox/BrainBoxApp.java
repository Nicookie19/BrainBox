package brainbox;

import javax.swing.SwingUtilities;

public class BrainBoxApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            boolean devMode = Boolean.parseBoolean(System.getProperty("brainbox.dev", "false"))
                    || "true".equalsIgnoreCase(System.getenv("BRAINBOX_DEV"));
            if (devMode) {
                Database.getInstance();
                User brainmaster = Database.getInstance().authenticate("brainmaster", "admin123", Role.BRAINMASTER);
                if (brainmaster == null) {
                    brainmaster = new User("brainmaster", "admin123", Role.BRAINMASTER);
                }
                new MainMenuFrame(brainmaster).setVisible(true);
            } else {
                new SplashFrame().setVisible(true);
            }
        });
    }
}

package brainbox;

import java.awt.*;
import javax.swing.*;

public final class UIUtils {
    private UIUtils() {}

    public static void styleButton(JButton button) {
        button.setBackground(new Color(255, 204, 51));
        button.setForeground(Color.DARK_GRAY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
    }

    public static void styleHeaderLabel(JLabel label) {
        label.setFont(new Font("SansSerif", Font.BOLD, 28));
        label.setForeground(Color.WHITE);
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static JLabel createHeader(String text) {
        JLabel header = new JLabel(text, SwingConstants.CENTER);
        styleHeaderLabel(header);
        return header;
    }
}

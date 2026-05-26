package brainbox;

import javax.swing.*;
import java.awt.*;

public class SettingsFrame extends JFrame {
    private final JComboBox<String> difficultyCombo = new JComboBox<>(new String[] {"Easy", "Moderate", "Hard"});

    public SettingsFrame() {
        setTitle("BrainBox Settings");
        setSize(380, 240);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        Difficulty saved = Database.getInstance().getPreferredDifficulty();
        difficultyCombo.setSelectedItem(saved.displayName());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Default quiz difficulty:"), gbc);
        gbc.gridx = 1;
        form.add(difficultyCombo, gbc);

        JButton saveButton = new JButton("Save");
        JButton closeButton = new JButton("Close");

        saveButton.addActionListener(e -> saveSettings());
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(closeButton);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(form, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void saveSettings() {
        Difficulty selected = Difficulty.fromString((String) difficultyCombo.getSelectedItem());
        Database.getInstance().setPreferredDifficulty(selected);
        JOptionPane.showMessageDialog(this, "Settings saved: " + selected.displayName(), "Settings", JOptionPane.INFORMATION_MESSAGE);
    }
}

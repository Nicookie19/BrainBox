package brainbox;

import javax.swing.*;
import java.awt.*;

public class SplashFrame extends JFrame {
    private final JProgressBar progressBar = new JProgressBar();

    public SplashFrame() {
        setTitle("BrainBox - Loading");
        setSize(420, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        loadResources();
    }

    private void initUI() {
        JLabel label = new JLabel("BrainBox: Offline Java Learning Platform", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));

        progressBar.setIndeterminate(false);
        progressBar.setMinimum(0);
        progressBar.setMaximum(100);
        progressBar.setValue(0);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(label, BorderLayout.NORTH);
        content.add(progressBar, BorderLayout.CENTER);
        content.add(new JLabel("Initializing offline quiz data...", SwingConstants.CENTER), BorderLayout.SOUTH);

        setContentPane(content);
    }

    private void loadResources() {
        Timer timer = new Timer(40, null);
        timer.addActionListener(e -> {
            int value = progressBar.getValue() + 5;
            progressBar.setValue(value);
            if (value >= 100) {
                timer.stop();
                Database.getInstance();
                SwingUtilities.invokeLater(() -> {
                    new LoginFrame().setVisible(true);
                    dispose();
                });
            }
        });
        timer.start();
    }
}
